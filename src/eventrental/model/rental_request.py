from __future__ import annotations

from datetime import date
from threading import RLock
from typing import Any
from uuid import UUID, uuid4

from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.equipment import Equipment
from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.service.position_storage_exception import PositionStorageException
from eventrental.state.new_state import NewState

_CODE_REQUIRED = "Поле equipmentCode є обов'язковим і має містити текст."
_NAME_REQUIRED = "Поле equipmentName є обов'язковим і має містити текст."
_QUANTITY_RANGE = "Поле requestedQuantity має бути цілим числом від 1 до 100."
_AVAILABILITY_VALUES = ("Поле availabilityStatus має дорівнювати AVAILABLE, "
                        "PARTIALLY_AVAILABLE або UNAVAILABLE.")


class RentalRequest:
    """Заявка на прокат обладнання."""

    def __init__(self, event, position_storage_service):
        if event is None:
            raise ValueError("Захід обов'язковий.")
        if not event.event_date > date.today():
            raise ValueError("Дата заходу має бути пізніше за сьогоднішню дату.")
        if position_storage_service is None:
            raise ValueError("Сервіс сховища обов'язковий.")
        self._id = uuid4()
        self._event = event
        self._organizer_name = "Організатор демо"
        self._positions: list[RequestPosition] = []
        self._damage_reports: list = []
        self._return_inspections: list = []
        self.equipment_set = None
        self.status = RentalRequestStatus.NEW
        self.state = NewState()
        self._position_storage_service = position_storage_service
        self._lock = RLock()

    @property
    def id(self) -> UUID:
        return self._id

    @property
    def event(self):
        return self._event

    @property
    def organizer_name(self) -> str:
        return self._organizer_name

    @organizer_name.setter
    def organizer_name(self, organizer_name: str) -> None:
        if not isinstance(organizer_name, str) or not organizer_name.strip():
            raise ValueError("Назва організатора обов'язкова.")
        self._organizer_name = organizer_name

    @property
    def positions(self) -> tuple[RequestPosition, ...]:
        with self._lock:
            return tuple(self._positions)

    @property
    def damage_reports(self) -> tuple:
        return tuple(self._damage_reports)

    @property
    def return_inspections(self) -> tuple:
        return tuple(self._return_inspections)

    def add_position(self, position: RequestPosition) -> None:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                raise RuntimeError("Позиції можна змінювати лише у стані NEW.")
            if position is None:
                raise ValueError("Позиція заявки обов'язкова.")
            self._position_storage_service.save_position(self, position)
            self._positions.append(position)

    def read_positions(self) -> RentalRequestResult:
        with self._lock:
            try:
                loaded = []
                for row in self._position_storage_service.read_positions():
                    position = RequestPosition(
                        Equipment(row.equipment_code, row.equipment_name, "Веб-позиція"),
                        row.requested_quantity)
                    position.availability_status = AvailabilityStatus[row.availability_status]
                    loaded.append(position)
                self._positions[:] = loaded
                return RentalRequestResult.read_success(loaded)
            except PositionStorageException:
                return RentalRequestResult.STORAGE_FAILURE

    def add_request_position(self, request_position: RequestPosition | None) -> RentalRequestResult:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                return RentalRequestResult.STATE_CHANGE_FORBIDDEN

            code = self._required_text(
                None if request_position is None else request_position.request_equipment_code)
            if code is None:
                return RentalRequestResult.validation_failure(_CODE_REQUIRED)
            name = self._required_text(request_position.request_equipment_name)
            if name is None:
                return RentalRequestResult.validation_failure(_NAME_REQUIRED)
            quantity = self._valid_quantity(request_position.request_quantity)
            if quantity is None:
                return RentalRequestResult.validation_failure(_QUANTITY_RANGE)
            availability = self._valid_availability(request_position.request_availability_status)
            if availability is None:
                return RentalRequestResult.validation_failure(_AVAILABILITY_VALUES)

            try:
                duplicate = any(code == row.equipment_code
                                for row in self._position_storage_service.read_positions())
                if duplicate:
                    return RentalRequestResult.validation_failure(
                        f"Код обладнання {code} уже використано в заявці.")
                position = self._valid_position(code, name, quantity, availability)
                self._position_storage_service.save_position(self, position)
                self._positions.append(position)
                return RentalRequestResult.POSITION_ADDED
            except PositionStorageException:
                return RentalRequestResult.STORAGE_FAILURE

    def update_request_position(self, path_equipment_code: str,
                                request_position: RequestPosition | None) -> RentalRequestResult:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                return RentalRequestResult.STATE_CHANGE_FORBIDDEN
            try:
                if not self._position_exists(path_equipment_code):
                    return RentalRequestResult.position_not_found(path_equipment_code)
            except PositionStorageException:
                return RentalRequestResult.STORAGE_FAILURE

            code = self._required_text(
                None if request_position is None else request_position.request_equipment_code)
            if code is None:
                return RentalRequestResult.validation_failure(_CODE_REQUIRED)
            name = self._required_text(request_position.request_equipment_name)
            if name is None:
                return RentalRequestResult.validation_failure(_NAME_REQUIRED)
            quantity = self._valid_quantity(request_position.request_quantity)
            if quantity is None:
                return RentalRequestResult.validation_failure(_QUANTITY_RANGE)
            availability = self._valid_availability(request_position.request_availability_status)
            if availability is None:
                return RentalRequestResult.validation_failure(_AVAILABILITY_VALUES)
            if request_position.contains_request_code and path_equipment_code != code:
                return RentalRequestResult.validation_failure(
                    f"Код обладнання {code} у тілі має відповідати коду "
                    f"{path_equipment_code} у шляху.")

            try:
                position = self._valid_position(path_equipment_code, name, quantity, availability)
                self._position_storage_service.update_position(path_equipment_code, position)
                self._positions[:] = [existing for existing in self._positions
                                      if existing.equipment.id != path_equipment_code]
                self._positions.append(position)
                return RentalRequestResult.POSITION_UPDATED
            except PositionStorageException:
                return RentalRequestResult.STORAGE_FAILURE

    def remove_request_position(self, equipment_code: str) -> RentalRequestResult:
        with self._lock:
            if self.status != RentalRequestStatus.NEW:
                return RentalRequestResult.STATE_CHANGE_FORBIDDEN
            try:
                if not self._position_exists(equipment_code):
                    return RentalRequestResult.position_not_found(equipment_code)
                self._position_storage_service.delete_position(equipment_code)
                self._positions[:] = [existing for existing in self._positions
                                      if existing.equipment.id != equipment_code]
                return RentalRequestResult.POSITION_DELETED
            except PositionStorageException:
                return RentalRequestResult.STORAGE_FAILURE

    def _position_exists(self, equipment_code: str | None) -> bool:
        if equipment_code is None:
            return False
        return any(equipment_code == row.equipment_code
                   for row in self._position_storage_service.read_positions())

    @staticmethod
    def _required_text(value: Any) -> str | None:
        if not isinstance(value, str) or not value.strip():
            return None
        return value

    @staticmethod
    def _valid_quantity(value: Any) -> int | None:
        # Ціле число JSON (не bool, не дробове, не рядок) у межах 1..100, як у Java-версії.
        if isinstance(value, bool) or not isinstance(value, int):
            return None
        if value < 1 or value > 100:
            return None
        return value

    @staticmethod
    def _valid_availability(value: Any) -> AvailabilityStatus | None:
        if not isinstance(value, str):
            return None
        try:
            return AvailabilityStatus[value]
        except KeyError:
            return None

    @staticmethod
    def _valid_position(code: str, name: str, quantity: int,
                        availability: AvailabilityStatus) -> RequestPosition:
        position = RequestPosition(Equipment(code, name, "Веб-позиція"), quantity)
        position.availability_status = availability
        return position

    def add_damage_report(self, damage_report) -> None:
        self._damage_reports.append(damage_report)

    def add_return_inspection(self, inspection) -> None:
        if inspection is None:
            raise ValueError("Результат перевірки обов'язковий.")
        if any(value.equipment_item_id == inspection.equipment_item_id
               for value in self._return_inspections):
            raise RuntimeError("Повторна перевірка одиниці заборонена.")
        self._return_inspections.append(inspection)

    def reserve_items(self, warehouse_service) -> None:
        if warehouse_service is None:
            raise ValueError("Сервіс складу обов'язковий.")
        if self.equipment_set is None:
            raise RuntimeError("Комплект заявки ще не сформований.")
        for item in self.equipment_set.items:
            warehouse_service.reserve(item)
