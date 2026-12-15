from dataclasses import dataclass
from typing import Any

from eventrental.model.availability_status import AvailabilityStatus


@dataclass
class Equipment:
    equipment_id: str
    name: str


@dataclass
class RequestPosition:
    equipment_code: str
    equipment_name: str
    requested_quantity: int
    availability_status: AvailabilityStatus
    contains_request_code: bool = True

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
            equipment_code=equipment_code,
            equipment_name=equipment_name,
            requested_quantity=requested_quantity,
            availability_status=availability_status,
            contains_request_code=contains_request_code,
        )
