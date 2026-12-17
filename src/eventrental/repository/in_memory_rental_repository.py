from __future__ import annotations

from uuid import UUID

from eventrental.repository.equipment_repository import EquipmentRepository
from eventrental.repository.rental_request_repository import RentalRequestRepository


class InMemoryRentalRepository(RentalRequestRepository, EquipmentRepository):
    """Навчальна реалізація репозиторіїв із зберіганням даних у пам'яті."""

    def __init__(self):
        self._requests: dict[UUID, object] = {}
        self._equipment_by_id: dict[str, object] = {}

    def add_equipment(self, equipment) -> None:
        self._equipment_by_id[equipment.id] = equipment

    def save(self, request):
        self._requests[request.id] = request
        return request

    def find_by_id(self, id: UUID):
        return self._requests.get(id)

    def find_all(self) -> list:
        return list(self._requests.values())

    def find_equipment_by_id(self, id: str):
        return self._equipment_by_id.get(id)

    def find_item_by_id(self, item_id: str):
        for equipment in self._equipment_by_id.values():
            for item in equipment.items:
                if item.item_id == item_id:
                    return item
        return None

    def find_all_equipment(self) -> list:
        return list(self._equipment_by_id.values())
