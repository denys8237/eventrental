"""Порт RequestPositionTest: валідація позиції заявки й п'ять збережених атрибутів."""
import pytest

from eventrental.model.equipment import Equipment
from eventrental.model.rental_request import RentalRequest
from eventrental.model.request_item import RequestItem
from eventrental.model.request_position import RequestPosition
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def test_quantity_zero_rejected():
    with pytest.raises(ValueError, match="Кількість має бути не менше одного."):
        RequestPosition(Equipment("EQ", "Проектор", "Відео"), 0)


def test_position_keeps_equipment_and_quantity_and_is_request_item():
    light = RequestPosition(Equipment("LIGHT", "Світло", "Світло"), 2)
    assert isinstance(light, RequestItem)
    assert light.equipment.id == "LIGHT" and light.requested_quantity == 2
    assert RequestPosition(Equipment("ONE", "Одна", "Світло")).requested_quantity == 1


def test_factory_keeps_raw_values_without_validation():
    malformed = RequestPosition.from_request_values(None, "", "не число", "НЕВІДОМИЙ")
    assert malformed.request_equipment_code is None
    assert malformed.request_equipment_name == ""
    assert malformed.request_quantity == "не число"
    assert malformed.request_availability_status == "НЕВІДОМИЙ"
    assert malformed.contains_request_code is True


def test_saved_row_has_five_attributes():
    storage = FakePositionStorageService()
    request = RentalRequest(future_event("Атрибути"), storage)
    request.add_position(RequestPosition(Equipment("LIGHT", "Світло", "Світло"), 2))
    row = storage.read_positions()[0]
    assert (row.rental_request_id, row.equipment_code, row.equipment_name,
            row.requested_quantity, row.availability_status) == (
        str(request.id), "LIGHT", "Світло", 2, "UNAVAILABLE")
