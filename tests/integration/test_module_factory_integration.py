"""Заміна GuiceFactoryIntegrationTest: композиційний корінь, singleton-залежності й фабрика."""
from datetime import date

import pytest

from eventrental.di.event_rental_module import EventRentalModule
from eventrental.di.module_rental_request_factory import ModuleRentalRequestFactory
from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.persistence.sqlite_position_storage_service import SQLitePositionStorageService
from eventrental.web.fastapi_event_rental_web_server import FastAPIEventRentalWebServer
from tests.conftest import future_event


def test_module_singletons_and_factory(sqlite_connection):
    module = EventRentalModule(connection=sqlite_connection)
    factory = ModuleRentalRequestFactory(module)
    request = factory.create(future_event("Модуль", "Студія"))
    assert isinstance(request, RentalRequest)
    first, second = module.position_storage_service(), module.position_storage_service()
    assert isinstance(first, SQLitePositionStorageService) and first is second
    assert module.connection() is module.connection() is sqlite_connection
    assert isinstance(module.web_server(), FastAPIEventRentalWebServer)
    assert module.web_server() is module.web_server()
    with pytest.raises(ValueError) as error:
        factory.create(Event("Минуле", "Студія", date.today()))
    assert str(error.value) == "Дата заходу має бути пізніше за сьогоднішню дату."


def test_module_opens_database_in_given_path(tmp_path):
    module = EventRentalModule(tmp_path / "eventrental.db")
    try:
        module.position_storage_service().prepare_current_data_set()
        assert (tmp_path / "eventrental.db").exists()
    finally:
        module.connection().close()
