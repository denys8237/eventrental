"""Порт AvailabilityServiceTest: доступність конкретних одиниць."""
from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.equipment import Equipment
from eventrental.model.equipment_item import EquipmentItem
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.rental_request import RentalRequest
from eventrental.model.request_position import RequestPosition
from eventrental.repository.in_memory_rental_repository import InMemoryRentalRepository
from eventrental.service.in_memory_availability_service import InMemoryAvailabilityService
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def test_availability_of_items():
    repository = InMemoryRentalRepository()
    equipment = Equipment("LIGHT", "Світло", "Освітлення")
    one, two, three = (EquipmentItem(f"LIGHT-00{i}") for i in (1, 2, 3))
    for item in (one, two, three):
        equipment.add_item(item)
    repository.add_equipment(equipment)
    request = RentalRequest(future_event("Захід", days=2), FakePositionStorageService())
    request.add_position(RequestPosition(equipment, 1))
    availability = InMemoryAvailabilityService(repository)
    assert availability.check_availability(request)["LIGHT"] == 3
    one.status = EquipmentItemStatus.RESERVED
    two.status = EquipmentItemStatus.RESERVED
    assert availability.check_availability(request)["LIGHT"] == 1
    assert three.status == EquipmentItemStatus.AVAILABLE
    assert request.positions[0].availability_status == AvailabilityStatus.AVAILABLE

    speakers = Equipment("SPEAK", "Акустика", "Звук")
    speakers.add_item(EquipmentItem("SPEAK-001"))
    repository.add_equipment(speakers)
    first = RentalRequest(future_event("Захід 1", days=3), FakePositionStorageService())
    first.add_position(RequestPosition(speakers, 1))
    repository.save(first)
    second = RentalRequest(future_event("Захід 2", "Львів", days=4), FakePositionStorageService())
    second.add_position(RequestPosition(speakers, 1))
    repository.save(second)
    assert availability.check_availability(first)["SPEAK"] == 1
    assert availability.check_availability(second)["SPEAK"] == 1


def test_partial_and_unavailable_statuses():
    repository = InMemoryRentalRepository()
    equipment = Equipment("LIGHT", "Світло", "Освітлення")
    equipment.add_item(EquipmentItem("LIGHT-001"))
    request = RentalRequest(future_event(), FakePositionStorageService())
    request.add_position(RequestPosition(equipment, 2))
    availability = InMemoryAvailabilityService(repository)
    availability.check_availability(request)
    assert request.positions[0].availability_status == AvailabilityStatus.PARTIALLY_AVAILABLE
    equipment.items[0].status = EquipmentItemStatus.DAMAGED
    availability.check_availability(request)
    assert request.positions[0].availability_status == AvailabilityStatus.UNAVAILABLE
