"""Порт DamageServiceTest: реєстрація пошкодження та підтвердження огляду."""
from eventrental.model.equipment import Equipment
from eventrental.model.equipment_item import EquipmentItem
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.repository.in_memory_rental_repository import InMemoryRentalRepository
from eventrental.service.damage_service import DamageService
from eventrental.service.equipment_set_service import EquipmentSetService
from eventrental.service.in_memory_availability_service import InMemoryAvailabilityService
from eventrental.service.installation_service import InstallationService
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def test_damage_and_inspection_cycle():
    repository = InMemoryRentalRepository()
    light = Equipment("LIGHT", "Світло", "Освітлення")
    first, second, third = (EquipmentItem(f"LIGHT-00{i}") for i in (1, 2, 3))
    for item in (first, second, third):
        light.add_item(item)
    repository.add_equipment(light)
    request = RentalRequest(future_event("Повернення"), FakePositionStorageService())
    request.add_position(RequestPosition(light, 2))
    repository.save(request)
    set_service = EquipmentSetService(repository, repository, InMemoryAvailabilityService(repository))
    damage = DamageService(repository)
    early = damage.report_damage(request, "LIGHT-002", "Подряпина")
    assert not early.is_success()
    assert early.message == "Пошкодження можна фіксувати лише після демонтажу."
    assert set_service.form_set(request).is_success()
    installation = InstallationService()
    assert installation.start_installation(request).is_success()
    assert installation.complete_installation(request).is_success()
    assert installation.start_dismantling(request).is_success()

    blank = damage.report_damage(request, "LIGHT-002", " ")
    assert not blank.is_success() and blank.message == "Опис пошкодження не може бути порожнім."
    reported = damage.report_damage(request, "LIGHT-002", "Подряпина корпусу")
    assert reported.is_success()
    assert reported.message == "Пошкодження зареєстровано для одиниці LIGHT-002. Опис: Подряпина корпусу."
    assert len(request.damage_reports) == 1
    assert request.damage_reports[0].description == "Подряпина корпусу"
    assert second.status == EquipmentItemStatus.DAMAGED
    repeated = damage.report_damage(request, "LIGHT-002", "Ще раз")
    assert repeated.message == "Повторний звіт пошкодження для одиниці заборонено."
    outside = damage.report_damage(request, "LIGHT-003", "Чужа")
    assert outside.message == "Одиниця не належить комплекту цієї заявки."

    assert damage.mark_item_inspected(request, "LIGHT-001").message == "Одиницю LIGHT-001 перевірено."
    again = damage.mark_item_inspected(request, "LIGHT-001")
    assert not again.is_success() and again.message == "Повторна перевірка одиниці заборонена."
    returned = set_service.complete_return(request)
    assert returned.is_success() and returned.message == "Повернення підтверджено. Заявка завершена."
    assert request.status == RentalRequestStatus.COMPLETED
    assert first.status == EquipmentItemStatus.AVAILABLE
    assert third.status == EquipmentItemStatus.AVAILABLE
