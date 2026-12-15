import asyncio

from httpx import ASGITransport, AsyncClient

from eventrental.controller.event_rental_controller import EventRentalController
from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.service.sqlite_position_storage import SQLitePositionStorageService
from eventrental.view.event_rental_web_view import EventRentalWebView
from eventrental.web.fastapi_event_rental_web_server import FastAPIEventRentalWebServer
from tests.support.fake_position_storage_service import FakePositionStorageService


def build_app(storage):
    request = RentalRequest(Event("HTTP контракт", "Київ"), storage)
    controller = EventRentalController(request, EventRentalWebView())
    return FastAPIEventRentalWebServer(controller).app, request


def test_http_crud_failure_matrix_and_static_root():
    async def scenario():
        storage = FakePositionStorageService()
        app, request = build_app(storage)
        async with AsyncClient(
            transport=ASGITransport(app=app), base_url="http://test"
        ) as client:
            page = await client.get("/")
            added = await client.post("/api/EventRental", json={
                "equipmentCode": "LIGHT", "equipmentName": "Світло",
                "requestedQuantity": 2, "availabilityStatus": "AVAILABLE",
            })
            duplicate = await client.post("/api/EventRental", json={
                "equipmentCode": "LIGHT", "equipmentName": "Інше світло",
                "requestedQuantity": 1, "availabilityStatus": "AVAILABLE",
            })
            malformed = await client.post("/api/EventRental", content="{")
            mismatch = await client.put("/api/EventRental/LIGHT", json={
                "equipmentCode": "OTHER", "equipmentName": "Підміна",
                "requestedQuantity": 1, "availabilityStatus": "AVAILABLE",
            })
            updated = await client.put("/api/EventRental/LIGHT", json={
                "equipmentName": "Оновлене світло", "requestedQuantity": 3,
                "availabilityStatus": "PARTIALLY_AVAILABLE",
            })
            missing_update = await client.put("/api/EventRental/MISSING", json={
                "equipmentName": "Невідоме", "requestedQuantity": 1,
                "availabilityStatus": "AVAILABLE",
            })
            storage.fail_next_delete = "delete failed"
            delete_failure = await client.delete("/api/EventRental/LIGHT")
            deleted = await client.delete("/api/EventRental/LIGHT")
            missing_delete = await client.delete("/api/EventRental/LIGHT")
            request.set_status(RentalRequestStatus.COMPLETED)
            forbidden_post = await client.post("/api/EventRental", json={
                "equipmentCode": "NEW", "equipmentName": "Нове",
                "requestedQuantity": 1, "availabilityStatus": "AVAILABLE",
            })
            forbidden_put = await client.put("/api/EventRental/MISSING", json={})
            forbidden_delete = await client.delete("/api/EventRental/MISSING")
            return (
                page, added, duplicate, malformed, mismatch, updated, missing_update,
                delete_failure, deleted, missing_delete, forbidden_post, forbidden_put,
                forbidden_delete, storage, request,
            )

    (page, added, duplicate, malformed, mismatch, updated, missing_update,
     delete_failure, deleted, missing_delete, forbidden_post, forbidden_put,
     forbidden_delete, storage, request) = asyncio.run(scenario())
    assert page.status_code == 200 and "<html" in page.text.lower()
    assert added.status_code == 201 and added.json() == {"message": "Позицію додано."}
    assert duplicate.status_code == 400
    assert duplicate.json()["message"] == "Код обладнання LIGHT уже використано в заявці."
    assert malformed.status_code == 400
    assert malformed.json()["message"] == "Некоректне JSON-тіло запиту."
    assert mismatch.status_code == 400
    assert updated.status_code == 200
    assert missing_update.status_code == 404
    assert delete_failure.status_code == 500
    assert delete_failure.json()["message"] == "Не вдалося змінити дані."
    assert deleted.status_code == 200
    assert missing_delete.status_code == 404
    assert forbidden_post.status_code == forbidden_put.status_code == forbidden_delete.status_code == 409
    assert storage.rows == [] and request.positions == []


def test_http_storage_failures_for_each_operation():
    async def scenario():
        storage = FakePositionStorageService()
        app, _ = build_app(storage)
        async with AsyncClient(
            transport=ASGITransport(app=app), base_url="http://test"
        ) as client:
            storage.fail_reads = "read failed"
            failed_read = await client.get("/api/EventRental")
            storage.fail_reads = None
            storage.fail_next_save = "insert failed"
            failed_create = await client.post("/api/EventRental", json={
                "equipmentCode": "LIGHT", "equipmentName": "Світло",
                "requestedQuantity": 1, "availabilityStatus": "AVAILABLE",
            })
            saved = await client.post("/api/EventRental", json={
                "equipmentCode": "LIGHT", "equipmentName": "Світло",
                "requestedQuantity": 1, "availabilityStatus": "AVAILABLE",
            })
            storage.fail_next_update = "update failed"
            failed_update = await client.put("/api/EventRental/LIGHT", json={
                "equipmentName": "Змінене", "requestedQuantity": 1,
                "availabilityStatus": "AVAILABLE",
            })
            storage.fail_next_delete = "delete failed"
            failed_delete = await client.delete("/api/EventRental/LIGHT")
            return failed_read, failed_create, saved, failed_update, failed_delete, storage

    failed_read, failed_create, saved, failed_update, failed_delete, storage = asyncio.run(scenario())
    assert failed_read.status_code == 500
    assert failed_read.json() == {"message": "Не вдалося прочитати дані."}
    assert failed_create.status_code == 500 and saved.status_code == 201
    assert failed_update.status_code == 500 and failed_delete.status_code == 500
    assert len(storage.rows) == 1
    assert storage.rows[0].equipment_name == "Світло"


def test_composition_root_uses_isolated_sqlite_storage(tmp_path):
    from eventrental.main import create_app

    database = tmp_path / "eventrental.db"
    app = create_app(database)

    async def scenario():
        async with AsyncClient(
            transport=ASGITransport(app=app), base_url="http://test"
        ) as client:
            response = await client.get("/api/EventRental")
            return response

    response = asyncio.run(scenario())
    assert database.exists()
    assert response.status_code == 200
    assert response.json() == {"positions": []}
