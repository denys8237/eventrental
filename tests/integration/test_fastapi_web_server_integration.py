"""Порт JavalinEventRentalWebServerIntegrationTest: справжній HTTP-сервер на вільному порту й тимчасовій SQLite.

Для кожного маршруту є тест успішного запиту й тест відмови з перевіркою коду стану.
"""
from __future__ import annotations

import json
import socket
import urllib.error
import urllib.parse
import urllib.request

import pytest

from eventrental.controller.event_rental_controller import EventRentalController
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.view.event_rental_web_view import EventRentalWebView
from eventrental.web.fastapi_event_rental_web_server import FastAPIEventRentalWebServer
from tests.conftest import future_event
from tests.support.fake_position_storage_service import FakePositionStorageService

LIGHT = {"equipmentCode": "LIGHT", "equipmentName": "Світло", "requestedQuantity": 2,
         "availabilityStatus": "AVAILABLE"}


def free_port() -> int:
    with socket.socket() as probe:
        probe.bind(("127.0.0.1", 0))
        return probe.getsockname()[1]


class Client:
    def __init__(self, port: int):
        self.base = f"http://localhost:{port}"

    def send(self, method: str, path: str, body=None):
        data = None
        if body is not None:
            data = body.encode("utf-8") if isinstance(body, str) else json.dumps(body).encode("utf-8")
        request = urllib.request.Request(self.base + path, data=data, method=method,
                                         headers={"Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(request, timeout=10) as response:
                return response.status, response.read().decode("utf-8")
        except urllib.error.HTTPError as error:
            return error.code, error.read().decode("utf-8")

    def json(self, method: str, path: str, body=None):
        status, text = self.send(method, path, body)
        return status, json.loads(text)


@pytest.fixture
def running(sqlite_storage):
    request = RentalRequest(future_event("HTTP захід"), sqlite_storage)
    server = FastAPIEventRentalWebServer()
    port = free_port()
    server.start(EventRentalController(request, EventRentalWebView()), port)
    try:
        yield request, sqlite_storage, Client(port)
    finally:
        server.stop()


API = "/api/EventRental"


def item(code: str) -> str:
    return API + "/" + urllib.parse.quote(code, safe="")


def test_static_page_is_served(running):
    _, _, client = running
    status, text = client.send("GET", "/")
    assert status == 200 and "<html" in text.lower()
    assert client.send("GET", "/script.js")[0] == 200
    assert client.send("GET", "/style.css")[0] == 200


def test_get_success(running):
    _, _, client = running
    assert client.json("GET", API) == (200, {"positions": []})
    client.send("POST", API, LIGHT)
    status, data = client.json("GET", API)
    assert status == 200 and data["positions"] == [LIGHT]


def test_get_storage_failure_500(running, sqlite_connection):
    request, _, client = running
    sqlite_connection.execute("DROP TABLE request_positions")
    assert client.json("GET", API) == (500, {"message": "Не вдалося прочитати дані."})
    assert request.positions == ()


def test_post_success_201(running):
    request, storage, client = running
    code = "Світло / звук"
    body = dict(LIGHT, equipmentCode=code)
    assert client.json("POST", API, body) == (201, {"message": "Позицію додано."})
    assert storage.read_positions()[0].equipment_code == code
    assert request.positions[0].equipment.id == code


@pytest.mark.parametrize("body,message", [
    (dict(LIGHT, equipmentName="Інша назва"), "Код обладнання LIGHT уже використано в заявці."),
    (dict(LIGHT, equipmentCode="BIG", requestedQuantity=4294967297),
     "Поле requestedQuantity має бути цілим числом від 1 до 100."),
    (dict(LIGHT, equipmentCode="STR", requestedQuantity="5"),
     "Поле requestedQuantity має бути цілим числом від 1 до 100."),
    (dict(LIGHT, equipmentCode="FRAC", requestedQuantity=2.5),
     "Поле requestedQuantity має бути цілим числом від 1 до 100."),
    (dict(LIGHT, equipmentCode=""), "Поле equipmentCode є обов'язковим і має містити текст."),
    (dict(LIGHT, equipmentCode="X", availabilityStatus="UNKNOWN"),
     "Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE."),
    ("{", "Некоректне JSON-тіло запиту."),
    ("[]", "Некоректне JSON-тіло запиту."),
    ("", "Некоректне JSON-тіло запиту."),
    ("null", "Некоректне JSON-тіло запиту."),
])
def test_post_rejections_400_keep_data(running, body, message):
    request, storage, client = running
    client.send("POST", API, LIGHT)
    before = storage.read_positions()
    assert client.json("POST", API, body) == (400, {"message": message})
    assert storage.read_positions() == before and len(request.positions) == 1


def test_post_forbidden_state_409(running):
    request, _, client = running
    request.status = RentalRequestStatus.COMPLETED
    assert client.json("POST", API, LIGHT) == (
        409, {"message": "Зміну позицій можна виконувати лише у стані NEW."})


def test_put_success_200_without_body_code(running):
    _, storage, client = running
    client.send("POST", API, dict(LIGHT, equipmentCode="Світло / звук"))
    status, data = client.json("PUT", item("Світло / звук"), {
        "equipmentName": "Оновлене світло", "requestedQuantity": 3,
        "availabilityStatus": "PARTIALLY_AVAILABLE"})
    assert (status, data) == (200, {"message": "Позицію виправлено."})
    row = storage.read_positions()[0]
    assert (row.equipment_name, row.requested_quantity, row.availability_status) == (
        "Оновлене світло", 3, "PARTIALLY_AVAILABLE")


def test_put_rejections(running):
    request, storage, client = running
    client.send("POST", API, LIGHT)
    before = storage.read_positions()
    assert client.json("PUT", item("LIGHT"), dict(LIGHT, equipmentCode="OTHER")) == (
        400, {"message": "Код обладнання OTHER у тілі має відповідати коду LIGHT у шляху."})
    assert client.json("PUT", item("missing"), LIGHT)[0] == 404
    assert client.json("PUT", item("LIGHT"), "{")[0] == 400
    assert storage.read_positions() == before
    request.status = RentalRequestStatus.COMPLETED
    assert client.json("PUT", item("missing"), LIGHT)[0] == 409


def test_delete_success_200(running):
    request, storage, client = running
    client.send("POST", API, LIGHT)
    assert client.json("DELETE", item("LIGHT")) == (200, {"message": "Позицію видалено."})
    assert storage.read_positions() == [] and request.positions == ()


def test_delete_rejections(running):
    request, _, client = running
    assert client.json("DELETE", item("missing")) == (
        404, {"message": "Позицію з кодом обладнання missing не знайдено."})
    request.status = RentalRequestStatus.COMPLETED
    assert client.json("DELETE", item("missing"))[0] == 409


def test_unexpected_error_500():
    class FailingRequest(RentalRequest):
        def read_positions(self):
            raise RuntimeError("unexpected route failure")

    request = FailingRequest(future_event("Помилка"), FakePositionStorageService())
    server = FastAPIEventRentalWebServer()
    port = free_port()
    server.start(EventRentalController(request, EventRentalWebView()), port)
    try:
        assert Client(port).json("GET", API) == (
            500, {"message": "Сталася неочікувана помилка сервера."})
    finally:
        server.stop()


def test_start_on_busy_port_raises_and_stop_frees_port(sqlite_storage):
    request = RentalRequest(future_event(), sqlite_storage)
    controller = EventRentalController(request, EventRentalWebView())
    first, second = FastAPIEventRentalWebServer(), FastAPIEventRentalWebServer()
    port = free_port()
    first.start(controller, port)
    try:
        with pytest.raises(OSError):
            second.start(controller, port)
    finally:
        first.stop()
    second.start(controller, port)
    second.stop()
