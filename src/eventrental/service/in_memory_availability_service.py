from __future__ import annotations

from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.service.availability_service import AvailabilityService


class InMemoryAvailabilityService(AvailabilityService):
    """Перевіряє доступність конкретних одиниць на дату заявки."""

    def __init__(self, request_repository):
        self._request_repository = request_repository

    def check_availability(self, request) -> dict[str, int]:
        result: dict[str, int] = {}
        for position in request.positions:
            available = 0
            for item in sorted(position.equipment.items, key=lambda value: value.item_id):
                if item.status != EquipmentItemStatus.AVAILABLE:
                    continue
                reserved = False
                for other in self._request_repository.find_all():
                    if other.id == request.id:
                        continue
                    if other.event.event_date != request.event.event_date:
                        continue
                    if other.equipment_set is not None and any(
                            value is item for value in other.equipment_set.items):
                        reserved = True
                if not reserved:
                    available += 1
            result[position.equipment.id] = available
            if available == 0:
                position.availability_status = AvailabilityStatus.UNAVAILABLE
            elif available < position.requested_quantity:
                position.availability_status = AvailabilityStatus.PARTIALLY_AVAILABLE
            else:
                position.availability_status = AvailabilityStatus.AVAILABLE
        return result
