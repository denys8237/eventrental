from __future__ import annotations

from abc import abstractmethod

from eventrental.service.i_equipment_availability import IEquipmentAvailability


class AvailabilityService(IEquipmentAvailability):
    """Інтерфейс перевірки доступності обладнання."""

    @abstractmethod
    def check_availability(self, request) -> dict[str, int]: ...
