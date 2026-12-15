from __future__ import annotations

from datetime import date
from threading import RLock
from uuid import uuid4

from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.equipment import Equipment
from eventrental.model.rental_request_result import RentalRequestResult, ResultKind
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.state.new_state import NewState
from eventrental.service.position_storage import PositionStorageException


class RentalRequest:
    def __init__(self, event, storage):
        if event is None:
            raise ValueError("Захід обов'язковий.")
        if event.event_date <= date.today():
            raise ValueError("Дата заходу має бути пізніше за сьогоднішню дату.")
        if storage is None:
            raise ValueError("Сервіс сховища обов'язковий.")
        self.request_id = uuid4()
        self.event = event
        self.organizer_name = "Організатор демо"
        self.positions = []
        self.damage_reports = []
        self.return_inspections = []
        self.equipment_set = None
        self.status = RentalRequestStatus.NEW
        self.state = NewState()
        self.storage = storage
        self._lock = RLock()

    @property
    def id(self):
        return self.request_id

    def set_organizer_name(self, organizer_name: str):
        if not isinstance(organizer_name, str) or not organizer_name.strip():
            raise ValueError("Назва організатора обов'язкова.")
        self.organizer_name = organizer_name

    def add_position(self, position: RequestPosition):
        if self.status != RentalRequestStatus.NEW:
            raise RuntimeError("Позиції можна змінювати лише у стані NEW.")
        if position is None:
            raise ValueError("Позиція заявки обов'язкова.")
        with self._lock:
            self.storage.save_position(self, position)
            self.positions.append(position)

    def read_positions(self) -> RentalRequestResult:
        with self._lock:
            try:
                loaded = []
                for row in self.storage.read_positions():
                    position = RequestPosition(
                        Equipment(row.equipment_code, row.equipment_name, "Веб-позиція"),
                        row.requested_quantity,
                    )
                    position.set_availability_status(AvailabilityStatus(row.availability_status))
                    loaded.append(position)
                self.positions = loaded
                return RentalRequestResult(ResultKind.READ_SUCCESS, positions=tuple(loaded))
            except (PositionStorageException, ValueError):
                return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def add_request_position(self, position: RequestPosition) -> RentalRequestResult:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                return self._forbidden()
            failure = self._validate(position)
            if failure:
                return failure
            try:
                code = position.equipment_code
                if any(row.equipment_code == code for row in self.storage.read_positions()):
                    return self._validation(f"Код обладнання {code} уже використано в заявці.")
                converted = self._converted_position(position, code)
                self.storage.save_position(self, converted)
                self.positions.append(converted)
                return RentalRequestResult(ResultKind.POSITION_ADDED, "Позицію додано.")
            except PositionStorageException:
                return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def update_request_position(self, path_code: str, position: RequestPosition) -> RentalRequestResult:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                return self._forbidden()
            try:
                if not any(row.equipment_code == path_code for row in self.storage.read_positions()):
                    return RentalRequestResult(
                        ResultKind.NOT_FOUND,
                        f"Позицію з кодом обладнання {path_code} не знайдено.",
                    )
            except PositionStorageException:
                return RentalRequestResult(ResultKind.STORAGE_FAILURE)
            failure = self._validate(position)
            if failure:
                return failure
            if position.contains_request_code and position.equipment_code != path_code:
                return self._validation(
                    f"Код обладнання {position.equipment_code} у тілі має відповідати "
                    f"коду {path_code} у шляху."
                )
            try:
                converted = self._converted_position(position, path_code)
                self.storage.update_position(path_code, converted)
                self.positions = [value for value in self.positions if value.equipment_code != path_code]
                self.positions.append(converted)
                return RentalRequestResult(ResultKind.POSITION_UPDATED, "Позицію виправлено.")
            except PositionStorageException:
                return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def remove_request_position(self, equipment_code: str) -> RentalRequestResult:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                return self._forbidden()
            try:
                if not any(row.equipment_code == equipment_code for row in self.storage.read_positions()):
                    return RentalRequestResult(
                        ResultKind.NOT_FOUND,
                        f"Позицію з кодом обладнання {equipment_code} не знайдено.",
                    )
                self.storage.delete_position(equipment_code)
                self.positions = [value for value in self.positions if value.equipment_code != equipment_code]
                return RentalRequestResult(ResultKind.POSITION_DELETED, "Позицію видалено.")
            except PositionStorageException:
                return RentalRequestResult(ResultKind.STORAGE_FAILURE)

    def _validate(self, position):
        code = None if position is None else position.equipment_code
        name = None if position is None else position.equipment_name
        quantity = None if position is None else position.requested_quantity
        availability = None if position is None else position.availability_status
        if not isinstance(code, str) or not code.strip():
            return self._validation("Поле equipmentCode є обов'язковим і має містити текст.")
        if not isinstance(name, str) or not name.strip():
            return self._validation("Поле equipmentName є обов'язковим і має містити текст.")
        if (not isinstance(quantity, int) or isinstance(quantity, bool) or not 1 <= quantity <= 100):
            return self._validation("Поле requestedQuantity має бути цілим числом від 1 до 100.")
        if isinstance(availability, AvailabilityStatus):
            availability = availability.value
        if availability not in {status.value for status in AvailabilityStatus}:
            return self._validation(
                "Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE."
            )
        return None

    @staticmethod
    def _converted_position(position, code):
        status = position.availability_status
        if isinstance(status, AvailabilityStatus):
            status = status.value
        return RequestPosition(
            code, position.equipment_name, position.requested_quantity, AvailabilityStatus(status)
        )

    @staticmethod
    def _validation(message):
        return RentalRequestResult(ResultKind.VALIDATION_FAILURE, message)

    @staticmethod
    def _forbidden():
        return RentalRequestResult(
            ResultKind.STATE_CHANGE_FORBIDDEN,
            "Зміну позицій можна виконувати лише у стані NEW.",
        )

    def set_equipment_set(self, equipment_set):
        self.equipment_set = equipment_set

    def set_status(self, status):
        self.status = RentalRequestStatus(status)

    def set_state(self, state):
        self.state = state

    def add_damage_report(self, report):
        self.damage_reports.append(report)

    def add_return_inspection(self, inspection):
        if inspection is None:
            raise ValueError("Результат перевірки обов'язковий.")
        if any(value.equipment_item_id == inspection.equipment_item_id
               for value in self.return_inspections):
            raise RuntimeError("Повторна перевірка одиниці заборонена.")
        self.return_inspections.append(inspection)

    def reserve_items(self, warehouse_service):
        if warehouse_service is None:
            raise ValueError("Сервіс складу обов'язковий.")
        if self.equipment_set is None:
            raise RuntimeError("Комплект заявки ще не сформований.")
        for item in self.equipment_set.items:
            warehouse_service.reserve(item)
