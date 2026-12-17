"""Порт SQLitePositionStorageIntegrationTest: схема, обмеження, ключ і збереження рядків."""
import sqlite3

import pytest

from eventrental.model.equipment import Equipment
from eventrental.model.rental_request import RentalRequest
from eventrental.model.request_position import RequestPosition
from eventrental.service.position_storage_exception import PositionStorageException
from tests.conftest import future_event


def request(storage, name):
    return RentalRequest(future_event(name), storage)


def test_schema(sqlite_connection, sqlite_storage):
    columns = sqlite_connection.execute("PRAGMA table_info(request_positions)").fetchall()
    assert [(c[1], c[2].upper(), c[3], c[5]) for c in columns] == [
        ("rental_request_id", "TEXT", 1, 1), ("equipment_code", "TEXT", 1, 2),
        ("equipment_name", "TEXT", 1, 0), ("requested_quantity", "INTEGER", 1, 0),
        ("availability_status", "TEXT", 1, 0)]


def test_rows_persist_and_crud_by_code(sqlite_connection, sqlite_storage):
    request(sqlite_storage, "Перший").add_position(
        RequestPosition(Equipment("LIGHT", "Світло", "Освітлення"), 2))
    request(sqlite_storage, "Другий").add_position(
        RequestPosition(Equipment("SPEAK", "Акустика", "Звук"), 1))
    assert len(sqlite_storage.read_positions()) == 2
    sqlite_storage.prepare_current_data_set()
    before = sqlite_storage.read_positions()
    request(sqlite_storage, "Поточний").add_position(
        RequestPosition(Equipment("LIGHT2", "Світло 2", "Освітлення"), 2))
    assert len(sqlite_storage.read_positions()) == len(before) + 1
    assert [row.equipment_code for row in sqlite_storage.read_positions()] == ["LIGHT", "LIGHT2", "SPEAK"]
    sqlite_storage.update_position("LIGHT", RequestPosition(
        Equipment("LIGHT", "Оновлене світло", "Освітлення"), 3))
    assert any(row.equipment_name == "Оновлене світло" for row in sqlite_storage.read_positions())
    sqlite_storage.delete_position("LIGHT")
    assert not any(row.equipment_code == "LIGHT" for row in sqlite_storage.read_positions())
    with pytest.raises(PositionStorageException, match="Сховище не оновило позицію."):
        sqlite_storage.update_position("LIGHT", RequestPosition(Equipment("LIGHT", "Х", "Х"), 1))
    with pytest.raises(PositionStorageException, match="Сховище не видалило позицію."):
        sqlite_storage.delete_position("LIGHT")


@pytest.mark.parametrize("statement", [
    "INSERT INTO request_positions VALUES ('bad', 'INVALID', 'Invalid', 0, 'UNAVAILABLE')",
    "INSERT INTO request_positions VALUES ('bad-status', 'INVALID', 'Invalid', 1, 'UNKNOWN')",
    "INSERT INTO request_positions VALUES ('bad', '', 'Invalid', 1, 'UNAVAILABLE')",
])
def test_constraints(sqlite_connection, sqlite_storage, statement):
    with pytest.raises(sqlite3.IntegrityError):
        sqlite_connection.execute(statement)


def test_storage_failure_is_wrapped(sqlite_connection, sqlite_storage):
    sqlite_connection.execute("DROP TABLE request_positions")
    with pytest.raises(PositionStorageException, match="Не вдалося прочитати позиції зі SQLite."):
        sqlite_storage.read_positions()


def test_data_survives_reconnect(tmp_path):
    from eventrental.persistence.sqlite_position_storage_service import SQLitePositionStorageService
    path = tmp_path / "persist.db"
    first = sqlite3.connect(path)
    storage = SQLitePositionStorageService(first)
    storage.prepare_current_data_set()
    request(storage, "Перший запуск").add_position(RequestPosition(Equipment("LIGHT", "Світло", "Х"), 2))
    first.close()
    second = sqlite3.connect(path)
    again = SQLitePositionStorageService(second)
    again.prepare_current_data_set()
    assert [row.equipment_code for row in again.read_positions()] == ["LIGHT"]
    second.close()
