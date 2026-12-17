from __future__ import annotations

from abc import ABC, abstractmethod


class RentalRequestFactory(ABC):
    """Створює заявку з її runtime-залежностями."""

    @abstractmethod
    def create(self, event): ...
