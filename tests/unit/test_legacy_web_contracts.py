import errno
import sqlite3
import threading

import pytest

from eventrental.controller.event_rental_controller import EventRentalController
from eventrental.main import report_failure, run
from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_result import RentalRequestResult, ResultKind
from eventrental.model.request_position import RequestPosition
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.service.position_storage import RequestPositionRow
from eventrental.service.sqlite_position_storage import SQLitePositionStorageService
from eventrental.view.event_rental_web_response import EventRentalWebResponse
from eventrental.view.event_rental_web_view import EventRentalWebView
from tests.support.fake_position_storage_service import FakePositionStorageService


def new_request(storage=None):
    return RentalRequest(Event("Тест", "Київ"), storage or FakePositionStorageService())


def test_fake_storage_and_model_failures_do_not_change_rows_or_positions():
    storage = FakePositionStorageService()
    request = new_request(storage)
    position = RequestPosition.from_request_values("LIGHT", "Світло", 2, "AVAILABLE")
    storage.fail_next_save = "insert failed"
    assert request.add_request_position(position).kind == ResultKind.STORAGE_FAILURE
    assert storage.rows == [] and request.positions == []

    assert request.add_request_position(position).kind == ResultKind.POSITION_ADDED
    storage.fail_next_update = "update failed"
    updated = RequestPosition.from_request_values(
        "LIGHT", "Нове світло", 3, "AVAILABLE", contains_request_code=True
    )
    assert request.update_request_position("LIGHT", updated).kind == ResultKind.STORAGE_FAILURE
    assert storage.rows[0].equipment_name == "Світло"
    assert request.positions[0].equipment_name == "Світло"
    storage.fail_next_delete = "delete failed"
    assert request.remove_request_position("LIGHT").kind == ResultKind.STORAGE_FAILURE
    assert len(storage.rows) == len(request.positions) == 1


def test_storage_read_failure_keeps_existing_model_state():
    storage = FakePositionStorageService()
    request = new_request(storage)
    assert request.add_request_position(
        RequestPosition.from_request_values("LIGHT", "Світло", 1, "AVAILABLE")
    ).kind == ResultKind.POSITION_ADDED
    before = list(request.positions)
    storage.fail_reads = "read failed"
    assert request.read_positions().kind == ResultKind.STORAGE_FAILURE
    assert request.positions == before


def test_r4_is_serialized_for_concurrent_requests():
    storage = FakePositionStorageService()
    request = new_request(storage)
    barrier = threading.Barrier(3)
    results = []

    def attempt(name):
        barrier.wait()
        results.append(request.add_request_position(
            RequestPosition.from_request_values("LIGHT", name, 1, "AVAILABLE")
        ))

    threads = [threading.Thread(target=attempt, args=(name,)) for name in ("Світло", "Інше")]
    for thread in threads:
        thread.start()
    barrier.wait()
    for thread in threads:
        thread.join(timeout=3)
        assert not thread.is_alive()
    assert sum(result.kind == ResultKind.POSITION_ADDED for result in results) == 1
    assert len(storage.rows) == len(request.positions) == 1


def test_web_view_responses_keep_legacy_http_mapping():
    view = EventRentalWebView()
    assert isinstance(view.read(RentalRequestResult(ResultKind.READ_SUCCESS)), EventRentalWebResponse)
    assert view.read(RentalRequestResult(ResultKind.READ_SUCCESS)).status_code == 200
    assert view.read(RentalRequestResult(ResultKind.STORAGE_FAILURE)).data == {
        "message": "Не вдалося прочитати дані."
    }
    results = {
        ResultKind.POSITION_ADDED: 201,
        ResultKind.POSITION_UPDATED: 200,
        ResultKind.POSITION_DELETED: 200,
        ResultKind.VALIDATION_FAILURE: 400,
        ResultKind.NOT_FOUND: 404,
        ResultKind.STATE_CHANGE_FORBIDDEN: 409,
        ResultKind.STORAGE_FAILURE: 500,
    }
    for kind, status in results.items():
        response = view.mutation(RentalRequestResult(kind, "Повідомлення"))
        assert response.status_code == status
    assert view.malformed_request().data["message"] == "Некоректне JSON-тіло запиту."
    assert view.internal_server_error().status_code == 500


def test_controller_passes_raw_values_to_model_and_handles_put_path():
    storage = FakePositionStorageService()
    request = new_request(storage)
    controller = EventRentalController(request, EventRentalWebView())
    assert controller.create("", "", 2, "AVAILABLE").status_code == 400
    assert "equipmentCode" in controller.create("", "", 2, "AVAILABLE").data["message"]
    assert controller.create("LIGHT", "Світло", 2.5, "AVAILABLE").status_code == 400
    assert controller.create("LIGHT", "Світло", "5", "AVAILABLE").status_code == 400
    assert controller.create("LIGHT", "Світло", 2, "AVAILABLE").status_code == 201
    assert controller.update("LIGHT", "OTHER", True, "Інше", 1, "AVAILABLE").status_code == 400
    assert controller.update("LIGHT", None, False, "Змінене", 1, "AVAILABLE").status_code == 200
    assert controller.delete("MISSING").status_code == 404
    request.set_status(RentalRequestStatus.COMPLETED)
    assert controller.create("NEW", "Нова", 1, "AVAILABLE").status_code == 409


def test_sqlite_schema_constraints_crud_and_prepare_preserves_data(tmp_path):
    storage = SQLitePositionStorageService(tmp_path / "store.db")
    storage.prepare_current_data_set()
    request = new_request(storage)
    assert request.add_request_position(
        RequestPosition.from_request_values("LIGHT", "Світло", 2, "AVAILABLE")
    ).kind == ResultKind.POSITION_ADDED
    storage.prepare_current_data_set()
    assert len(storage.read_positions()) == 1
    with sqlite3.connect(storage.db_path) as connection:
        with pytest.raises(sqlite3.IntegrityError):
            connection.execute(
                "INSERT INTO request_positions VALUES ('bad', 'BAD', 'Invalid', 0, 'AVAILABLE')"
            )
        with pytest.raises(sqlite3.IntegrityError):
            connection.execute(
                "INSERT INTO request_positions VALUES ('bad', 'BAD', 'Invalid', 1, 'UNKNOWN')"
            )


def test_main_reports_port_and_unexpected_failures_with_distinct_codes(monkeypatch, capsys):
    assert report_failure(OSError(errno.EADDRINUSE, "Address already in use")) == 1
    assert "ВІДМОВА: Порт 8080 зайнятий." in capsys.readouterr().out
    assert report_failure(sqlite3.OperationalError("database unavailable")) == 2
    assert "Не вдалося відкрити або підготувати базу даних SQLite." in capsys.readouterr().out
    assert report_failure(RuntimeError("unexpected")) == 2
    assert "Не вдалося запустити вебсервер." in capsys.readouterr().out

    class FailedProbe:
        def bind(self, address):
            raise OSError(errno.EACCES, "Permission denied")

        def close(self):
            pass

        def fileno(self):
            return -1

    monkeypatch.setattr("eventrental.main.socket.socket", lambda *args: FailedProbe())
    with pytest.raises(SystemExit) as result:
        run()
    assert result.value.code == 2
    assert "Не вдалося запустити вебсервер." in capsys.readouterr().out


def test_main_port_conflict_exits_with_code_one(monkeypatch, capsys):
    class OccupiedProbe:
        def bind(self, address):
            raise OSError(errno.EADDRINUSE, "Address already in use")

        def close(self):
            pass

        def fileno(self):
            return -1

    monkeypatch.setattr("eventrental.main.socket.socket", lambda *args: OccupiedProbe())
    with pytest.raises(SystemExit) as result:
        run()
    assert result.value.code == 1
    assert capsys.readouterr().out.strip() == "ВІДМОВА: Порт 8080 зайнятий."
