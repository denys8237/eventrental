"""Порт RentalRequestTest: порядок предметних правил, CRUD та атомарність змін заявки."""
from __future__ import annotations

from datetime import date, timedelta

import pytest

from eventrental.model.equipment import Equipment
from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.service.position_storage_exception import PositionStorageException
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService

Kind = RentalRequestResult.Kind


def raw(code, name, quantity, status, contains_code=True):
    return RequestPosition.from_request_values(code, name, quantity, status, contains_code)


def assert_rejected(result, kind, detail=None):
    assert result.kind == kind
    if detail is not None:
        assert detail in result.message


def snapshot(request, storage):
    return storage.read_positions(), request.positions


def assert_unchanged(request, storage, before):
    assert (storage.read_positions(), request.positions) == before


def test_new_request_starts_in_new_with_default_organizer(request_with_fake):
    assert request_with_fake.status == RentalRequestStatus.NEW
    assert request_with_fake.organizer_name == "Організатор демо"


def test_full_rule_order_crud_and_atomicity():
    storage = FakePositionStorageService()
    request = RentalRequest(future_event(), storage)
    assert_rejected(request.add_request_position(raw(None, None, "wrong", "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "equipmentCode")
    assert_rejected(request.add_request_position(raw("LIGHT", " ", "wrong", "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "equipmentName")
    assert_rejected(request.add_request_position(raw("LIGHT", "Світло", 4294967297, "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "requestedQuantity")
    assert_rejected(request.add_request_position(raw("LIGHT", "Світло", "5", "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "requestedQuantity")
    assert_rejected(request.add_request_position(raw("LIGHT", "Світло", 5, "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "availabilityStatus")
    assert request.add_request_position(raw("LIGHT", "Світло", 2, "AVAILABLE")).kind == Kind.POSITION_ADDED

    saved = snapshot(request, storage)
    storage.fail_next_save("диск недоступний")
    with pytest.raises(PositionStorageException):
        request.add_position(RequestPosition(Equipment("FAIL", "Не збережено", "Тест"), 1))
    assert_unchanged(request, storage, saved)

    assert_rejected(request.add_request_position(raw("LIGHT", "Інше світло", 3, "UNAVAILABLE")),
                    Kind.VALIDATION_FAILURE, "LIGHT")
    assert_unchanged(request, storage, saved)
    assert_rejected(request.update_request_position("MISSING", raw(None, None, "bad", "UNKNOWN")),
                    Kind.NOT_FOUND, "MISSING")
    assert_rejected(request.update_request_position("LIGHT", raw("OTHER", "", "bad", "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "equipmentName")
    assert_rejected(request.update_request_position("LIGHT", raw("OTHER", "Нова назва", "bad", "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "requestedQuantity")
    assert_rejected(request.update_request_position("LIGHT", raw("OTHER", "Нова назва", 4, "UNKNOWN")),
                    Kind.VALIDATION_FAILURE, "availabilityStatus")
    assert_rejected(request.update_request_position("LIGHT", raw("OTHER", "Нова назва", 4, "AVAILABLE")),
                    Kind.VALIDATION_FAILURE, "Код обладнання")
    assert_unchanged(request, storage, saved)

    updated = request.update_request_position(
        "LIGHT", raw("LIGHT", "Нове світло", 4, "PARTIALLY_AVAILABLE", False))
    assert updated.kind == Kind.POSITION_UPDATED
    assert storage.read_positions()[0].equipment_name == "Нове світло"
    assert len(request.positions) == 1
    assert request.positions[0].equipment.name == "Нове світло"

    before_failure = snapshot(request, storage)
    storage.fail_next_update("imitation")
    assert request.update_request_position(
        "LIGHT", raw("LIGHT", "Не збережено", 4, "AVAILABLE")).kind == Kind.STORAGE_FAILURE
    assert_unchanged(request, storage, before_failure)

    request.status = RentalRequestStatus.COMPLETED
    assert request.add_request_position(raw("NEW", "Нове", 1, "AVAILABLE")).kind == Kind.STATE_CHANGE_FORBIDDEN
    assert request.update_request_position(
        "MISSING", raw(None, None, "bad", "UNKNOWN")).kind == Kind.STATE_CHANGE_FORBIDDEN
    assert request.remove_request_position("MISSING").kind == Kind.STATE_CHANGE_FORBIDDEN
    request.status = RentalRequestStatus.NEW

    assert request.remove_request_position("MISSING").kind == Kind.NOT_FOUND
    storage.fail_next_delete("imitation")
    assert request.remove_request_position("LIGHT").kind == Kind.STORAGE_FAILURE
    assert len(storage.read_positions()) == 1 and len(request.positions) == 1
    assert request.remove_request_position("LIGHT").kind == Kind.POSITION_DELETED
    assert storage.read_positions() == [] and request.positions == ()


@pytest.mark.parametrize("days", [-1, 0])
def test_constructor_rejects_today_and_past(days):
    with pytest.raises(ValueError, match="пізніше"):
        RentalRequest(Event("Минуле", "Київ", date.today() + timedelta(days=days)),
                      FakePositionStorageService())


def test_successful_messages_match_java(request_with_fake):
    assert request_with_fake.add_request_position(
        raw("LIGHT", "Світло", 2, "AVAILABLE")).message == "Позицію додано."
    assert request_with_fake.update_request_position(
        "LIGHT", raw("LIGHT", "Світло", 3, "AVAILABLE")).message == "Позицію виправлено."
    assert request_with_fake.remove_request_position("LIGHT").message == "Позицію видалено."


def test_read_failure_keeps_collection(request_with_fake, fake_storage):
    request_with_fake.add_request_position(raw("LIGHT", "Світло", 2, "AVAILABLE"))
    before = request_with_fake.positions
    fake_storage.fail_reads("imitation")
    assert request_with_fake.read_positions().kind == Kind.STORAGE_FAILURE
    assert request_with_fake.positions == before


def test_unexpected_read_failure_is_not_hidden(request_with_fake, fake_storage):
    fake_storage.fail_reads_unexpectedly("unexpected")
    with pytest.raises(RuntimeError, match="unexpected"):
        request_with_fake.read_positions()


def test_organizer_name_validation(request_with_fake):
    with pytest.raises(ValueError, match="Назва організатора обов'язкова."):
        request_with_fake.organizer_name = " "
    request_with_fake.organizer_name = "Олена"
    assert request_with_fake.organizer_name == "Олена"
