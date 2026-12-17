"""Порт EquipmentSetServiceTest: повне та неповне комплектування."""
import pytest

from eventrental.model.equipment import Equipment
from eventrental.model.equipment_item import EquipmentItem
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.repository.in_memory_rental_repository import InMemoryRentalRepository
from eventrental.service.equipment_set_service import EquipmentSetService
from eventrental.service.in_memory_availability_service import InMemoryAvailabilityService
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def service(repository):
    return EquipmentSetService(repository, repository, InMemoryAvailabilityService(repository))


def new_request(name="Захід"):
    return RentalRequest(future_event(name), FakePositionStorageService())


def test_full_set_and_incomplete_set():
    repository = InMemoryRentalRepository()
    light = Equipment("LIGHT", "Світло", "Освітлення")
    for index in (1, 2, 3):
        light.add_item(EquipmentItem(f"LIGHT-00{index}"))
    repository.add_equipment(light)
    full = new_request("Повний комплект")
    full.add_position(RequestPosition(light, 2))
    repository.save(full)
    result = service(repository).form_set(full)
    assert result.is_success() and result.message == "Комплект успішно сформовано."
    assert full.status == RentalRequestStatus.EQUIPMENT_SET_READY
    assert {item.item_id for item in full.equipment_set.items} == {"LIGHT-001", "LIGHT-002"}
    with pytest.raises(RuntimeError, match="Дублювання одиниці в комплекті заборонено."):
        full.equipment_set.add_item(repository.find_item_by_id("LIGHT-001"))

    speakers = Equipment("SPEAK", "Акустика", "Звук")
    speakers.add_item(EquipmentItem("SPEAK-1"))
    repository.add_equipment(speakers)
    request = new_request()
    request.add_position(RequestPosition(speakers, 2))
    repository.save(request)
    rejected = service(repository).form_set(request)
    assert not rejected.is_success()
    assert rejected.message == "Недостатньо доступного обладнання: Акустика"
    assert request.positions


def assert_unchanged_after_rejected_set(request, *items):
    assert request.status == RentalRequestStatus.NEW and request.equipment_set is None
    for item in items:
        assert item.status == EquipmentItemStatus.AVAILABLE and item.assigned_request_id is None


def test_duplicate_positions_rejected():
    repository = InMemoryRentalRepository()
    equipment = Equipment("DUPLICATE", "Світлове обладнання", "Світло")
    first, second = EquipmentItem("DUPLICATE-001"), EquipmentItem("DUPLICATE-002")
    equipment.add_item(first)
    equipment.add_item(second)
    repository.add_equipment(equipment)
    request = new_request("Дубльована заявка")
    request.add_position(RequestPosition(equipment, 1))
    request.add_position(RequestPosition(equipment, 1))
    repository.save(request)
    result = service(repository).form_set(request)
    assert not result.is_success() and "дубльован" in result.message
    assert_unchanged_after_rejected_set(request, first, second)


def test_duplicate_inventory_items_rejected():
    repository = InMemoryRentalRepository()
    equipment = Equipment("DUPLICATE-ITEM", "Світлове обладнання", "Світло")
    first, duplicate = EquipmentItem("SHARED-001"), EquipmentItem("SHARED-001")
    equipment.add_item(first)
    equipment.add_item(duplicate)
    repository.add_equipment(equipment)
    request = new_request("Дубльована одиниця")
    request.add_position(RequestPosition(equipment, 2))
    repository.save(request)
    result = service(repository).form_set(request)
    assert not result.is_success() and "дубльован" in result.message
    assert_unchanged_after_rejected_set(request, first, duplicate)


def test_empty_request_and_wrong_state():
    repository = InMemoryRentalRepository()
    request = new_request()
    assert service(repository).form_set(request).message == "Заявка не містить позицій."
    assert service(repository).form_set(None).message == "Заявку не знайдено."
    assert service(repository).complete_return(request).message == (
        "Повернення неможливе в поточному стані заявки.")
