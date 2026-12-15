import pytest

from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.service.sqlite_position_storage import SQLitePositionStorageService


@pytest.fixture
def temporary_storage(tmp_path):
    storage = SQLitePositionStorageService(tmp_path / "eventrental.db")
    storage.prepare_current_data_set()
    return storage


@pytest.fixture
def rental_request(temporary_storage):
    return RentalRequest(Event("Корпоративна конференція"), temporary_storage)
