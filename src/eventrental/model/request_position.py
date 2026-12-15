from typing import Any

from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.equipment import Equipment


class RequestPosition:
    def __init__(
        self,
        equipment_code: Any,
        equipment_name: Any = None,
        requested_quantity: Any = None,
        availability_status: Any = None,
        contains_request_code: bool = True,
    ):
        self.equipment = None
        if isinstance(equipment_code, Equipment):
            self.equipment = equipment_code
            quantity = 1 if equipment_name is None else equipment_name
            if not isinstance(quantity, int) or quantity < 1:
                raise ValueError("Кількість має бути не менше одного.")
            self.equipment_code = equipment_code.equipment_id
            self.equipment_name = equipment_code.name
            self.requested_quantity = quantity
            self.availability_status = AvailabilityStatus.UNAVAILABLE
            self.contains_request_code = True
        else:
            self.equipment_code = equipment_code
            self.equipment_name = equipment_name
            self.requested_quantity = requested_quantity
            self.availability_status = availability_status
            self.contains_request_code = contains_request_code
            if (
                isinstance(equipment_code, str)
                and equipment_code.strip()
                and isinstance(equipment_name, str)
                and equipment_name.strip()
            ):
                self.equipment = Equipment(equipment_code, equipment_name)

    @property
    def request_equipment_code(self):
        return self.equipment_code

    @property
    def request_equipment_name(self):
        return self.equipment_name

    @property
    def request_quantity(self):
        return self.requested_quantity

    @property
    def request_availability_status(self):
        return self.availability_status

    def set_availability_status(self, status):
        self.availability_status = status

    @classmethod
    def from_request_values(
        cls,
        equipment_code: Any,
        equipment_name: Any,
        requested_quantity: Any,
        availability_status: Any,
        contains_request_code: bool = True,
    ) -> "RequestPosition":
        return cls(
            equipment_code,
            equipment_name,
            requested_quantity,
            availability_status,
            contains_request_code,
        )
