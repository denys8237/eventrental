from __future__ import annotations

from eventrental.model.rental_participant import RentalParticipant
from eventrental.service.i_equipment_availability import IEquipmentAvailability


class Installer(RentalParticipant, IEquipmentAvailability):
    """Роль Монтажника."""

    def __init__(self, id: str, name: str, installation_service, availability_service):
        super().__init__(id, name)
        self._installation_service = installation_service
        self._availability_service = availability_service

    def start_installation(self, request):
        return self._installation_service.start_installation(request)

    def complete_installation(self, request):
        return self._installation_service.complete_installation(request)

    def start_dismantling(self, request):
        return self._installation_service.start_dismantling(request)

    def check_availability(self, request) -> dict[str, int]:
        return self._availability_service.check_availability(request)

    @property
    def role_name(self) -> str:
        return "Installer"
