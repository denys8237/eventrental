from __future__ import annotations

from eventrental.model.rental_participant import RentalParticipant
from eventrental.service.i_equipment_availability import IEquipmentAvailability


class Organizer(RentalParticipant, IEquipmentAvailability):
    """Роль Організатора."""

    def __init__(self, id: str, name: str, rental_request_service, availability_service):
        super().__init__(id, name)
        self._rental_request_service = rental_request_service
        self._availability_service = availability_service

    def create_request(self, event):
        return self._rental_request_service.create_request(event)

    def add_position(self, request, equipment_id: str, quantity: int):
        return self._rental_request_service.add_position(request, equipment_id, quantity)

    def check_availability(self, request) -> dict[str, int]:
        return self._availability_service.check_availability(request)

    @property
    def role_name(self) -> str:
        return "Organizer"
