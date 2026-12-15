from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.service.availability_service import AvailabilityService


class InMemoryAvailabilityService(AvailabilityService):
    def __init__(self, request_repository):
        self.request_repository = request_repository

    def check_availability(self, request):
        result = {}
        others = self.request_repository.find_all()
        for position in request.positions:
            available = 0
            for item in sorted(position.equipment.items, key=lambda value: value.item_id):
                if item.status != EquipmentItemStatus.AVAILABLE:
                    continue
                reserved = any(
                    other.request_id != request.request_id
                    and other.event.event_date == request.event.event_date
                    and other.equipment_set is not None
                    and item in other.equipment_set.items
                    for other in others
                )
                if not reserved:
                    available += 1
            result[position.equipment.equipment_id] = available
            if available == 0:
                position.set_availability_status(AvailabilityStatus.UNAVAILABLE)
            elif available < position.requested_quantity:
                position.set_availability_status(AvailabilityStatus.PARTIALLY_AVAILABLE)
            else:
                position.set_availability_status(AvailabilityStatus.AVAILABLE)
        return result
