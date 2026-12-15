from datetime import date, timedelta

import pytest

from eventrental.model.equipment import Equipment
from eventrental.model.equipment_item import EquipmentItem
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.equipment_set import EquipmentSet
from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.model.return_inspection import InspectionResult, ReturnInspection
from eventrental.repository.in_memory_rental_repository import InMemoryRentalRepository
from eventrental.service.availability_service import AvailabilityService
from eventrental.service.damage_service import DamageService
from eventrental.service.equipment_set_service import EquipmentSetService
from eventrental.service.in_memory_availability_service import InMemoryAvailabilityService
from eventrental.service.installation_service import InstallationService
from eventrental.service.operation_result import OperationResult
from eventrental.service.rental_request_service import RentalRequestService
from eventrental.role.installer import Installer
from eventrental.role.organizer import Organizer
from eventrental.role.rental_manager import RentalManager
from tests.support.fake_position_storage_service import FakePositionStorageService


def build_request(name="Тест", days=1):
    return RentalRequest(
        Event(name, "Київ", date.today() + timedelta(days=days)),
        FakePositionStorageService(),
    )


def build_equipment(code="LIGHT", quantity=3):
    equipment = Equipment(code, "Світло", "Освітлення")
    for index in range(1, quantity + 1):
        equipment.add_item(EquipmentItem(f"{code}-{index:03d}"))
    return equipment


def test_request_position_validation_and_raw_values():
    with pytest.raises(ValueError, match="Кількість має бути не менше одного"):
        RequestPosition(Equipment("EQ", "Проектор"), 0)
    position = RequestPosition(Equipment("LIGHT", "Світло"), 2)
    assert position.equipment.equipment_id == "LIGHT"
    assert position.requested_quantity == 2
    raw = RequestPosition.from_request_values(None, "", "не число", "НЕВІДОМИЙ")
    assert (raw.equipment_code, raw.equipment_name, raw.requested_quantity) == (None, "", "не число")


def test_state_transitions_and_installation_failure():
    request = build_request()
    assert request.state.can_form_equipment_set()
    assert not request.state.can_start_installation()
    result = InstallationService().start_installation(request)
    assert not result.is_success()
    assert request.status == RentalRequestStatus.NEW
    with pytest.raises(RuntimeError, match="Демонтаж неможливий до монтажу"):
        request.state.start_dismantling(request)


def test_availability_and_set_forming_success_and_rejections():
    repository = InMemoryRentalRepository()
    equipment = build_equipment()
    repository.add_equipment(equipment)
    request = build_request()
    request.add_position(RequestPosition(equipment, 2))
    repository.save(request)
    availability = InMemoryAvailabilityService(repository)
    assert isinstance(availability, AvailabilityService)
    assert availability.check_availability(request) == {"LIGHT": 3}
    service = EquipmentSetService(repository, repository, availability)
    result = service.form_set(request)
    assert result.is_success()
    assert request.status == RentalRequestStatus.EQUIPMENT_SET_READY
    assert [item.item_id for item in request.equipment_set.items] == ["LIGHT-001", "LIGHT-002"]
    with pytest.raises(RuntimeError, match="Дублювання одиниці"):
        request.equipment_set.add_item(equipment.items[0])

    scarce = build_request("Мало")
    one = build_equipment("SPEAK", 1)
    scarce.add_position(RequestPosition(one, 2))
    repository.save(scarce)
    rejected = EquipmentSetService(repository, repository, availability).form_set(scarce)
    assert not rejected.is_success()
    assert scarce.status == RentalRequestStatus.NEW
    assert scarce.equipment_set is None
    assert one.items[0].status == EquipmentItemStatus.AVAILABLE


def test_availability_respects_same_day_reservations():
    repository = InMemoryRentalRepository()
    equipment = build_equipment("SPEAK", 1)
    repository.add_equipment(equipment)
    day = date.today() + timedelta(days=2)
    first = RentalRequest(Event("Перша", "Київ", day), FakePositionStorageService())
    second = RentalRequest(Event("Друга", "Львів", day), FakePositionStorageService())
    first.add_position(RequestPosition(equipment, 1))
    second.add_position(RequestPosition(equipment, 1))
    repository.save(first)
    repository.save(second)
    availability = InMemoryAvailabilityService(repository)
    assert availability.check_availability(first)["SPEAK"] == 1
    assert availability.check_availability(second)["SPEAK"] == 1


def test_damage_inspection_and_return_lifecycle():
    repository = InMemoryRentalRepository()
    equipment = build_equipment()
    repository.add_equipment(equipment)
    request = build_request()
    request.add_position(RequestPosition(equipment, 2))
    repository.save(request)
    availability = InMemoryAvailabilityService(repository)
    sets = EquipmentSetService(repository, repository, availability)
    assert sets.form_set(request).is_success()
    installer = InstallationService()
    assert installer.start_installation(request).is_success()
    assert installer.complete_installation(request).is_success()
    assert installer.start_dismantling(request).is_success()
    damage = DamageService(repository)
    assert not damage.report_damage(request, "LIGHT-002", " ").is_success()
    assert damage.report_damage(request, "LIGHT-002", "Подряпина корпусу").is_success()
    report = request.damage_reports[0]
    assert report.description == "Подряпина корпусу"
    assert equipment.items[1].status == EquipmentItemStatus.DAMAGED
    assert not damage.report_damage(request, "LIGHT-002", "Повтор").is_success()
    assert damage.mark_item_inspected(request, "LIGHT-001").is_success()
    assert not damage.mark_item_inspected(request, "LIGHT-001").is_success()
    assert sets.complete_return(request).is_success()
    assert request.status == RentalRequestStatus.COMPLETED
    assert equipment.items[0].status == EquipmentItemStatus.AVAILABLE
    assert equipment.items[1].status == EquipmentItemStatus.DAMAGED
    assert request.equipment_set.is_all_items_inspected()


def test_return_inspection_validation_and_set_membership():
    healthy = ReturnInspection("item", InspectionResult.HEALTHY)
    assert healthy.result == InspectionResult.HEALTHY
    with pytest.raises(ValueError, match="Пошкоджений результат потребує звіту"):
        ReturnInspection("item", InspectionResult.DAMAGED)
    equipment = build_equipment("EQ")
    request = build_request()
    equipment_set = EquipmentSet(request)
    equipment_set.add_item(equipment.items[0])
    with pytest.raises(ValueError, match="поза комплектом"):
        equipment_set.add_return_inspection(healthy)


def test_rental_request_service_roles_and_factory():
    repository = InMemoryRentalRepository()
    equipment = build_equipment("LIGHT")
    repository.add_equipment(equipment)
    factory = lambda event: RentalRequest(event, FakePositionStorageService())
    service = RentalRequestService(repository, repository, factory)
    event = Event("Захід", "Київ", date.today() + timedelta(days=5))
    assert service.create_request(event).is_success()
    request = repository.find_all()[0]
    assert service.add_position(request, "LIGHT", 1).message == "Позицію додано."
    assert service.find_by_id(request.request_id) is request
    availability = InMemoryAvailabilityService(repository)
    sets = EquipmentSetService(repository, repository, availability)
    damage = DamageService(repository)
    installer = Installer("I-1", "Іван", InstallationService(), availability)
    organizer = Organizer("O-1", "Оля", service, availability)
    manager = RentalManager("M-1", "Марія", availability, sets, damage)
    assert installer.get_role_name() == "Installer"
    assert organizer.get_participant_description(True) == "Organizer: Оля"
    assert manager.get_participant_description() == "Марія"
    assert organizer.check_availability(request)["LIGHT"] == 3
    assert not OperationResult.failure("помилка").is_success()
