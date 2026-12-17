"""Порт EventRentalWebViewTest: перетворення предметних результатів на HTTP-контракт."""
from eventrental.model.equipment import Equipment
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.model.request_position import RequestPosition
from eventrental.view.event_rental_web_view import EventRentalWebView
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService


def test_view_status_codes_and_messages():
    view = EventRentalWebView()
    request = RentalRequest(future_event("Вигляд"), FakePositionStorageService())
    assert view.read(request.read_positions()).status_code == 200
    failure = view.read(RentalRequestResult.STORAGE_FAILURE)
    assert (failure.status_code, failure.data) == (500, {"message": "Не вдалося прочитати дані."})
    assert view.mutation(RentalRequestResult.POSITION_ADDED).status_code == 201
    assert view.mutation(RentalRequestResult.POSITION_UPDATED).status_code == 200
    assert view.mutation(RentalRequestResult.POSITION_DELETED).status_code == 200
    assert view.mutation(RentalRequestResult.validation_failure("x")).status_code == 400
    assert view.mutation(RentalRequestResult.NOT_FOUND).status_code == 404
    assert view.mutation(RentalRequestResult.STATE_CHANGE_FORBIDDEN).status_code == 409
    storage = view.mutation(RentalRequestResult.STORAGE_FAILURE)
    assert (storage.status_code, storage.data) == (500, {"message": "Не вдалося змінити дані."})
    assert view.mutation(RentalRequestResult.read_success([])).status_code == 500
    assert view.malformed_request().data == {"message": "Некоректне JSON-тіло запиту."}
    error = view.internal_server_error()
    assert error.status_code == 500 and "помилка сервера" in error.data["message"]


def test_positions_json_fields_in_java_order():
    position = RequestPosition(Equipment("LIGHT", "Світло", "Веб-позиція"), 2)
    data = EventRentalWebView().read(RentalRequestResult.read_success([position])).data
    assert data == {"positions": [{"equipmentCode": "LIGHT", "equipmentName": "Світло",
                                   "requestedQuantity": 2, "availabilityStatus": "UNAVAILABLE"}]}
    assert list(data["positions"][0]) == [
        "equipmentCode", "equipmentName", "requestedQuantity", "availabilityStatus"]
