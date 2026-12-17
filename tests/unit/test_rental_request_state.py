"""Порт RentalRequestStateTest: допустимі й недопустимі переходи станів."""
import pytest

from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.service.installation_service import InstallationService
from eventrental.state.completed_state import CompletedState
from eventrental.state.rental_request_state import RentalRequestState
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def test_new_state_transitions():
    request = RentalRequest(future_event("Захід"), FakePositionStorageService())
    assert not request.state.can_start_installation()
    assert request.state.can_form_equipment_set()
    result = InstallationService().start_installation(request)
    assert not result.is_success()
    assert result.message == ("Початок монтажу відхилено. Причина: монтаж неможливий у поточному "
                              "стані заявки. Поточний стан: NEW.")
    assert request.status == RentalRequestStatus.NEW
    with pytest.raises(RuntimeError, match="Демонтаж неможливий до монтажу."):
        request.state.start_dismantling(request)


def test_state_is_abstract_contract():
    with pytest.raises(TypeError):
        RentalRequestState()
    assert isinstance(CompletedState(), RentalRequestState)
