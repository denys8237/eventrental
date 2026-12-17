from __future__ import annotations

from abc import ABC, abstractmethod


class IEquipmentAvailability(ABC):
    """Контракт перевірки доступності обладнання для заявки."""

    @abstractmethod
    def check_availability(self, request) -> dict[str, int]: ...
