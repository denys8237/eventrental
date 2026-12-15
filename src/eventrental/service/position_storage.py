from dataclasses import dataclass


@dataclass(frozen=True)
class RequestPositionRow:
    rental_request_id: str
    equipment_code: str
    equipment_name: str
    requested_quantity: int
    availability_status: str
