from dataclasses import dataclass

from typing import Protocol


class PositionStorageException(RuntimeError):
    pass


@dataclass(frozen=True)
class RequestPositionRow:
    rental_request_id: str
    equipment_code: str
    equipment_name: str
    requested_quantity: int
    availability_status: str


class PositionStorageService(Protocol):
    def prepare_current_data_set(self) -> None: ...
    def read_positions(self) -> list[RequestPositionRow]: ...
    def save_position(self, request, position) -> None: ...
    def update_position(self, equipment_code: str, position) -> None: ...
    def delete_position(self, equipment_code: str) -> None: ...
