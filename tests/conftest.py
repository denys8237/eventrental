from __future__ import annotations

import sqlite3
from datetime import date, timedelta

import pytest

from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.persistence.sqlite_position_storage_service import SQLitePositionStorageService
from tests.support.fake_position_storage_service import FakePositionStorageService


def future_event(name: str = "Тест", location: str = "Київ", days: int = 1) -> Event:
    return Event(name, location, date.today() + timedelta(days=days))


@pytest.fixture
def fake_storage() -> FakePositionStorageService:
    return FakePositionStorageService()


@pytest.fixture
def request_with_fake(fake_storage) -> RentalRequest:
    return RentalRequest(future_event(), fake_storage)


@pytest.fixture
def sqlite_connection(tmp_path):
    connection = sqlite3.connect(tmp_path / "eventrental-test.db", check_same_thread=False)
    yield connection
    connection.close()


@pytest.fixture
def sqlite_storage(sqlite_connection) -> SQLitePositionStorageService:
    storage = SQLitePositionStorageService(sqlite_connection)
    storage.prepare_current_data_set()
    return storage
