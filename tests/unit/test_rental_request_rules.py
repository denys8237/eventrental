import pytest

from eventrental.model.request_position import RequestPosition
from eventrental.model.rental_request_result import ResultKind


def position(code="CHAIR", name="Стілець", quantity=1, availability="AVAILABLE"):
    return RequestPosition(code, name, quantity, availability)


@pytest.mark.parametrize("code,name", [("", "Стілець"), ("   ", "Стілець"), ("CHAIR", ""), ("CHAIR", "   ")])
def test_r1_required_text(rental_request, code, name):
    result = rental_request.add_request_position(position(code, name))
    assert result.kind == ResultKind.VALIDATION_FAILURE


@pytest.mark.parametrize("quantity", [0, 101, 1.5, "10", True, None])
def test_r2_quantity(rental_request, quantity):
    result = rental_request.add_request_position(position(quantity=quantity))
    assert result.kind == ResultKind.VALIDATION_FAILURE
    assert result.message == "Поле requestedQuantity має бути цілим числом від 1 до 100."


@pytest.mark.parametrize("availability", ["BAD", "", None])
def test_r3_availability(rental_request, availability):
    result = rental_request.add_request_position(position(availability=availability))
    assert result.kind == ResultKind.VALIDATION_FAILURE


def test_r4_duplicate_code_uses_stored_rows_without_changes(rental_request):
    assert rental_request.add_request_position(position()).kind == ResultKind.POSITION_ADDED
    before = list(rental_request.positions)
    duplicate = rental_request.add_request_position(position(name="Інша назва"))
    assert duplicate.kind == ResultKind.VALIDATION_FAILURE
    assert duplicate.message == "Код обладнання CHAIR уже використано в заявці."
    assert len(rental_request.storage.read_positions()) == 1
    assert rental_request.positions == before


def test_r5_put_body_code_must_match_path(rental_request):
    assert rental_request.add_request_position(position()).kind == ResultKind.POSITION_ADDED
    mismatch = RequestPosition.from_request_values("OTHER", "Нова назва", 2, "AVAILABLE")
    result = rental_request.update_request_position("CHAIR", mismatch)
    assert result.kind == ResultKind.VALIDATION_FAILURE
    assert result.message == "Код обладнання OTHER у тілі має відповідати коду CHAIR у шляху."
    assert rental_request.storage.read_positions()[0].equipment_name == "Стілець"


def test_r6_blocks_all_mutations_and_r7_reports_missing_positions(rental_request):
    from eventrental.model.rental_request_status import RentalRequestStatus

    rental_request.set_status(RentalRequestStatus.COMPLETED)
    assert rental_request.add_request_position(position()).kind == ResultKind.STATE_CHANGE_FORBIDDEN
    assert rental_request.update_request_position("MISSING", position()).kind == ResultKind.STATE_CHANGE_FORBIDDEN
    assert rental_request.remove_request_position("MISSING").kind == ResultKind.STATE_CHANGE_FORBIDDEN
    rental_request.set_status(RentalRequestStatus.NEW)
    update = rental_request.update_request_position("MISSING", position())
    delete = rental_request.remove_request_position("MISSING")
    assert update.kind == delete.kind == ResultKind.NOT_FOUND
    assert update.message == delete.message == "Позицію з кодом обладнання MISSING не знайдено."
