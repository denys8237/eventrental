from __future__ import annotations

from abc import ABC, abstractmethod


class WarehouseService(ABC):
    """Сервіс складського обліку обладнання."""

    @abstractmethod
    def get_available_quantity(self, equipment_id: str) -> int: ...

    @abstractmethod
    def reserve(self, item) -> bool: ...

    @abstractmethod
    def release(self, item) -> None: ...
