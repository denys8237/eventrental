from __future__ import annotations

from abc import ABC, abstractmethod
from uuid import UUID


class RentalRequestRepository(ABC):
    """Контракт сховища заявок."""

    @abstractmethod
    def save(self, request): ...

    @abstractmethod
    def find_by_id(self, id: UUID):
        """Повертає заявку або None (аналог Optional)."""

    @abstractmethod
    def find_all(self) -> list: ...
