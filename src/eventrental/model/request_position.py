from __future__ import annotations

from typing import Any

from eventrental.model.equipment import Equipment
from eventrental.model.request_item import RequestItem


class RequestPosition(RequestItem):
    """Позиція заявки на конкретний тип обладнання."""

    def __init__(self, equipment, requested_quantity: int = 1):
        super().__init__(equipment, requested_quantity)
        self._request_equipment_code = equipment.id
        self._request_equipment_name = equipment.name
        self._request_quantity = requested_quantity
        self._request_availability_status = self.availability_status.value
        self._contains_request_code = True

    @classmethod
    def from_request_values(cls, equipment_code: Any, equipment_name: Any,
                            requested_quantity: Any, availability_status: Any,
                            contains_request_code: bool = True) -> RequestPosition:
        """Створює позицію зі значень запиту без перевірки й без винятків."""
        position = cls.__new__(cls)
        RequestItem.__init__(position, Equipment("REQUEST", "Необроблене значення", "Запит"), 1)
        position._request_equipment_code = equipment_code
        position._request_equipment_name = equipment_name
        position._request_quantity = requested_quantity
        position._request_availability_status = availability_status
        position._contains_request_code = contains_request_code
        return position

    @property
    def request_equipment_code(self) -> Any:
        return self._request_equipment_code

    @property
    def request_equipment_name(self) -> Any:
        return self._request_equipment_name

    @property
    def request_quantity(self) -> Any:
        return self._request_quantity

    @property
    def request_availability_status(self) -> Any:
        return self._request_availability_status

    @property
    def contains_request_code(self) -> bool:
        return self._contains_request_code
