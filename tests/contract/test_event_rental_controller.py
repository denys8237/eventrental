"""Порт EventRentalControllerTest: контролер передає необроблені значення моделі та вигляду."""
from eventrental.controller.event_rental_controller import EventRentalController
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.view.event_rental_web_view import EventRentalWebView
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def test_controller_contract():
    request = RentalRequest(future_event("Контрольний захід"), FakePositionStorageService())
    controller = EventRentalController(request, EventRentalWebView())
    empty = controller.create("", "", 2, "AVAILABLE")
    assert empty.status_code == 400 and "equipmentCode" in empty.data["message"]
    assert controller.create("LIGHT", "Світло", 2.5, "AVAILABLE").status_code == 400
    assert controller.create("LIGHT", "Світло", "5", "AVAILABLE").status_code == 400
    assert controller.create("LIGHT", "Світло", 4294967297, "AVAILABLE").status_code == 400
    assert controller.create("LIGHT", "Світло", 2, "AVAILABLE").status_code == 201
    assert controller.update("LIGHT", "OTHER", True, "Нове світло", 3, "AVAILABLE").status_code == 400
    assert controller.update("LIGHT", None, False, "Нове світло", 3, "AVAILABLE").status_code == 200
    assert controller.read().data["positions"][0]["equipmentName"] == "Нове світло"
    assert controller.delete("UNKNOWN").status_code == 404
    assert controller.malformed_request().status_code == 400
    request.status = RentalRequestStatus.COMPLETED
    assert controller.create("NEW", "Нова позиція", 1, "AVAILABLE").status_code == 409
