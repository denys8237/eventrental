from __future__ import annotations

from abc import ABC, abstractmethod


class EquipmentRepository(ABC):
    """Контракт сховища каталогу обладнання."""

    @abstractmethod
    def find_equipment_by_id(self, id: str):
        """Повертає тип обладнання або None (аналог Optional)."""

    @abstractmethod
    def find_item_by_id(self, item_id: str):
        """Повертає одиницю обладнання або None (аналог Optional)."""

    @abstractmethod
    def find_all_equipment(self) -> list: ...
