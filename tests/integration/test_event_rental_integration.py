"""Порт EventRentalIntegrationTest: повний сценарій заявки до завершення повернення через ролі."""
from eventrental.model.equipment import Equipment
from eventrental.model.equipment_item import EquipmentItem
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.repository.in_memory_rental_repository import InMemoryRentalRepository
from eventrental.role.installer import Installer
from eventrental.role.organizer import Organizer
from eventrental.role.rental_manager import RentalManager
from eventrental.service.damage_service import DamageService
from eventrental.service.equipment_set_service import EquipmentSetService
from eventrental.service.in_memory_availability_service import InMemoryAvailabilityService
from eventrental.service.installation_service import InstallationService
from eventrental.service.rental_request_factory import RentalRequestFactory
from eventrental.service.rental_request_service import RentalRequestService
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


class FakeRequestFactory(RentalRequestFactory):
    def create(self, event):
        return RentalRequest(event, FakePositionStorageService())


def test_full_scenario_with_services():
    repository = InMemoryRentalRepository()
    light = Equipment("LIGHT", "Світло", "Освітлення")
    for index in (1, 2, 3):
        light.add_item(EquipmentItem(f"LIGHT-00{index}"))
    repository.add_equipment(light)
    requests = RentalRequestService(repository, repository, FakeRequestFactory())
    created = requests.create_request(future_event("Конференція", "Львів", 7))
    assert created.is_success() and created.message.startswith("Заявку створено. Номер: ")
    request = repository.find_all()[0]
    assert requests.find_by_id(request.id) is request
    assert requests.add_position(request, "LIGHT", 2).is_success()
    assert requests.add_position(request, "LIGHT", 1).message == "Цей тип обладнання вже додано до заявки."
    assert requests.add_position(request, "NONE", 1).message == "Тип обладнання не знайдено."
    availability = InMemoryAvailabilityService(repository)
    set_service = EquipmentSetService(repository, repository, availability)
    assert set_service.form_set(request).is_success()
    assert len(request.equipment_set.items) == 2
    installation = InstallationService()
    assert installation.start_installation(request).is_success()
    assert installation.complete_installation(request).is_success()
    assert installation.start_dismantling(request).is_success()
    damage = DamageService(repository)
    assert damage.report_damage(request, "LIGHT-002", "Подряпина корпусу").is_success()
    assert damage.mark_item_inspected(request, "LIGHT-001").is_success()
    assert set_service.complete_return(request).is_success()
    assert request.status == RentalRequestStatus.COMPLETED
    assert len(request.damage_reports) == 1
    assert repository.find_item_by_id("LIGHT-002").status == EquipmentItemStatus.DAMAGED
    assert repository.find_item_by_id("LIGHT-003").status == EquipmentItemStatus.AVAILABLE


def test_full_scenario_with_roles():
    repository = InMemoryRentalRepository()
    light = Equipment("LIGHT", "Світло", "Освітлення")
    for index in (1, 2):
        light.add_item(EquipmentItem(f"LIGHT-00{index}"))
    repository.add_equipment(light)
    availability = InMemoryAvailabilityService(repository)
    set_service = EquipmentSetService(repository, repository, availability)
    damage = DamageService(repository)
    organizer = Organizer("O-1", "Олена", RentalRequestService(
        repository, repository, FakeRequestFactory()), availability)
    manager = RentalManager("M-1", "Марко", availability, set_service, damage)
    installer = Installer("I-1", "Іван", InstallationService(), availability)
    assert organizer.get_participant_description(True) == "Organizer: Олена"
    assert manager.get_participant_description(False) == "RentalManager"
    assert installer.get_participant_description() == "Іван"
    assert organizer.create_request(future_event()).is_success()
    request = repository.find_all()[0]
    assert organizer.add_position(request, "LIGHT", 2).is_success()
    assert organizer.check_availability(request) == {"LIGHT": 2}
    assert manager.form_equipment_set(request).is_success()
    assert installer.start_installation(request).is_success()
    assert installer.complete_installation(request).is_success()
    assert installer.start_dismantling(request).is_success()
    assert manager.report_damage(request, "LIGHT-002", "Тріщина").is_success()
    result = manager.complete_return_with_inspection(request, "LIGHT-001")
    assert result.is_success()
    assert result.message == "Одиницю LIGHT-001 перевірено. Повернення завершено. Стан: COMPLETED."
