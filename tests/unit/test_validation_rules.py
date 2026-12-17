"""Для кожного правила R1-R7 модель відмовляє й не змінює ні сховище, ні колекцію."""
from __future__ import annotations

import pytest

from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService

Kind = RentalRequestResult.Kind
QUANTITY = "Поле requestedQuantity має бути цілим числом від 1 до 100."
AVAILABILITY = "Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE."


@pytest.fixture
def prepared():
    storage = FakePositionStorageService()
    request = RentalRequest(future_event(), storage)
    request.add_request_position(RequestPosition.from_request_values("LIGHT", "Світло", 2, "AVAILABLE"))
    return request, storage


def state(request, storage):
    return storage.read_positions(), request.positions


def raw(code="NEW", name="Нове", quantity=1, status="AVAILABLE", contains=True):
    return RequestPosition.from_request_values(code, name, quantity, status, contains)


def check(prepared, operation, kind, message):
    request, storage = prepared
    before = state(request, storage)
    result = operation(request)
    assert result.kind == kind
    assert result.message == message
    assert state(request, storage) == before


@pytest.mark.parametrize("code", [None, "", "   ", 5, True])
def test_r1_equipment_code_required(prepared, code):
    check(prepared, lambda r: r.add_request_position(raw(code=code)), Kind.VALIDATION_FAILURE,
          "Поле equipmentCode є обов'язковим і має містити текст.")


@pytest.mark.parametrize("name", [None, "", "   ", 7])
def test_r1_equipment_name_required(prepared, name):
    check(prepared, lambda r: r.add_request_position(raw(name=name)), Kind.VALIDATION_FAILURE,
          "Поле equipmentName є обов'язковим і має містити текст.")


@pytest.mark.parametrize("quantity", [0, -1, 101, 4294967297, 2.5, 2.0, "5", True, None, [1], {"a": 1}])
def test_r2_quantity_integer_1_to_100(prepared, quantity):
    check(prepared, lambda r: r.add_request_position(raw(quantity=quantity)),
          Kind.VALIDATION_FAILURE, QUANTITY)


@pytest.mark.parametrize("quantity", [1, 100])
def test_r2_quantity_bounds_accepted(prepared, quantity):
    request, _ = prepared
    assert request.add_request_position(raw(quantity=quantity)).kind == Kind.POSITION_ADDED


@pytest.mark.parametrize("status", ["UNKNOWN", "available", "", None, 1])
def test_r3_availability_status(prepared, status):
    check(prepared, lambda r: r.add_request_position(raw(status=status)),
          Kind.VALIDATION_FAILURE, AVAILABILITY)


def test_r4_unique_equipment_code(prepared):
    check(prepared, lambda r: r.add_request_position(raw(code="LIGHT", name="Інше")),
          Kind.VALIDATION_FAILURE, "Код обладнання LIGHT уже використано в заявці.")


def test_r5_body_code_matches_path(prepared):
    check(prepared, lambda r: r.update_request_position("LIGHT", raw(code="OTHER")),
          Kind.VALIDATION_FAILURE, "Код обладнання OTHER у тілі має відповідати коду LIGHT у шляху.")


@pytest.mark.parametrize("operation", [
    lambda r: r.add_request_position(raw()),
    lambda r: r.update_request_position("LIGHT", raw(code="LIGHT")),
    lambda r: r.remove_request_position("LIGHT"),
])
def test_r6_changes_only_in_new(prepared, operation):
    request, _ = prepared
    request.status = RentalRequestStatus.COMPLETED
    check(prepared, operation, Kind.STATE_CHANGE_FORBIDDEN,
          "Зміну позицій можна виконувати лише у стані NEW.")


def test_r6_is_checked_before_r7(prepared):
    request, _ = prepared
    request.status = RentalRequestStatus.EQUIPMENT_SET_READY
    check(prepared, lambda r: r.update_request_position("MISSING", raw(code=None)),
          Kind.STATE_CHANGE_FORBIDDEN, "Зміну позицій можна виконувати лише у стані NEW.")


@pytest.mark.parametrize("operation", [
    lambda r: r.update_request_position("MISSING", raw(code=None, name=None, quantity="x", status="?")),
    lambda r: r.remove_request_position("MISSING"),
])
def test_r7_position_must_exist(prepared, operation):
    check(prepared, operation, Kind.NOT_FOUND, "Позицію з кодом обладнання MISSING не знайдено.")
