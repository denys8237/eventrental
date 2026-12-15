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
