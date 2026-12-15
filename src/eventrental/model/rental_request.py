from __future__ import annotations

from uuid import uuid4

from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.rental_request_result import RentalRequestResult, ResultKind
from eventrental.model.request_position import RequestPosition


class PositionStorageException(Exception):
    pass


class RentalRequest:
    def __init__(self, event, storage):
        self.request_id = uuid4()
        self.event = event
        self.status = "NEW"
        self.storage = storage
        self.positions = []

    def read_positions(self) -> RentalRequestResult:
        try:
            rows = self.storage.read_positions()
            loaded = [
                RequestPosition(
                    equipment_code=row.equipment_code,
                    equipment_name=row.equipment_name,
                    requested_quantity=row.requested_quantity,
                    availability_status=AvailabilityStatus(row.availability_status),
                )
                for row in rows
            ]
            self.positions = loaded
            return RentalRequestResult(ResultKind.READ_SUCCESS, positions=tuple(loaded))
        except Exception:
            return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def add_request_position(self, position: RequestPosition) -> RentalRequestResult:
        if self.status != "NEW":
            return self._forbidden()
        failure = self._validate(position)
        if failure:
            return failure
        try:
            rows = self.storage.read_positions()
            code = position.equipment_code
            if any(row.equipment_code == code for row in rows):
                return self._validation(f"Код обладнання {code} уже використано в заявці.")
            converted = self._converted_position(position, code)
            self.storage.save_position(self, converted)
            self.positions.append(converted)
            return RentalRequestResult(ResultKind.POSITION_ADDED, "Позицію додано.")
        except Exception:
            return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def update_request_position(self, path_code: str, position: RequestPosition) -> RentalRequestResult:
        if self.status != "NEW":
            return self._forbidden()
        try:
            if not any(row.equipment_code == path_code for row in self.storage.read_positions()):
                return RentalRequestResult(ResultKind.NOT_FOUND, f"Позицію з кодом обладнання {path_code} не знайдено.")
        except Exception:
            return RentalRequestResult(ResultKind.STORAGE_FAILURE)

        failure = self._validate(position)
        if failure:
            return failure
        body_code = position.equipment_code
        if position.contains_request_code and body_code != path_code:
            return self._validation(
                f"Код обладнання {body_code} у тілі має відповідати коду {path_code} у шляху."
            )
        try:
            converted = self._converted_position(position, path_code)
            self.storage.update_position(path_code, converted)
            self.positions = [p for p in self.positions if p.equipment_code != path_code]
            self.positions.append(converted)
            return RentalRequestResult(ResultKind.POSITION_UPDATED, "Позицію виправлено.")
        except Exception:
            return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def remove_request_position(self, equipment_code: str) -> RentalRequestResult:
        if self.status != "NEW":
            return self._forbidden()
        try:
            if not any(row.equipment_code == equipment_code for row in self.storage.read_positions()):
                return RentalRequestResult(ResultKind.NOT_FOUND, f"Позицію з кодом обладнання {equipment_code} не знайдено.")
            self.storage.delete_position(equipment_code)
            self.positions = [p for p in self.positions if p.equipment_code != equipment_code]
            return RentalRequestResult(ResultKind.POSITION_DELETED, "Позицію видалено.")
        except Exception:
            return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def _validate(self, position: RequestPosition) -> RentalRequestResult | None:
        if not isinstance(position.equipment_code, str) or not position.equipment_code.strip():
            return self._validation("Поле equipmentCode є обов'язковим і має містити текст.")
        if not isinstance(position.equipment_name, str) or not position.equipment_name.strip():
            return self._validation("Поле equipmentName є обов'язковим і має містити текст.")
        if not isinstance(position.requested_quantity, int) or isinstance(position.requested_quantity, bool):
            return self._validation("Поле requestedQuantity має бути цілим числом від 1 до 100.")
        if not 1 <= position.requested_quantity <= 100:
            return self._validation("Поле requestedQuantity має бути цілим числом від 1 до 100.")
        if not isinstance(position.availability_status, str) or position.availability_status not in {
            "AVAILABLE", "PARTIALLY_AVAILABLE", "UNAVAILABLE"
        }:
            return self._validation(
                "Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE."
            )
        return None

    def _converted_position(self, position: RequestPosition, code: str) -> RequestPosition:
        return RequestPosition(
            equipment_code=code,
            equipment_name=position.equipment_name,
            requested_quantity=position.requested_quantity,
            availability_status=AvailabilityStatus(position.availability_status),
        )

    @staticmethod
    def _validation(message: str) -> RentalRequestResult:
        return RentalRequestResult(ResultKind.VALIDATION_FAILURE, message)

    @staticmethod
    def _forbidden() -> RentalRequestResult:
        return RentalRequestResult(
            ResultKind.STATE_CHANGE_FORBIDDEN,
            "Зміну позицій можна виконувати лише у стані NEW.",
        )
