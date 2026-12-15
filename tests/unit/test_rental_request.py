from eventrental.model.availability_status import AvailabilityStatus
from eventrental.model.request_position import RequestPosition
from eventrental.model.rental_request_result import ResultKind


def test_empty_read(rental_request):
    result = rental_request.read_positions()
    assert result.kind == ResultKind.READ_SUCCESS
    assert result.positions == ()


def test_add_and_read(rental_request):
    position = RequestPosition(
        "CHAIR",
        "Стілець",
        10,
        "AVAILABLE",
    )
    result = rental_request.add_request_position(position)
    assert result.kind == ResultKind.POSITION_ADDED

    read_result = rental_request.read_positions()
    assert len(read_result.positions) == 1
    assert read_result.positions[0].availability_status == AvailabilityStatus.AVAILABLE
