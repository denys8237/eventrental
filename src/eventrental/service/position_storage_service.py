from __future__ import annotations

from abc import ABC, abstractmethod

from eventrental.service.request_position_row import RequestPositionRow


class PositionStorageService(ABC):
    """Абстракція збереження та читання позицій заявки."""

    @abstractmethod
    def prepare_current_data_set(self) -> None: ...

    @abstractmethod
    def save_position(self, request, position) -> None: ...

    @abstractmethod
    def read_positions(self) -> list[RequestPositionRow]: ...

    @abstractmethod
    def update_position(self, equipment_code: str, position) -> None: ...

    @abstractmethod
    def delete_position(self, equipment_code: str) -> None: ...
