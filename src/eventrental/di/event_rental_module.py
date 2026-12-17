from __future__ import annotations

import sqlite3
from pathlib import Path

from eventrental.persistence.sqlite_position_storage_service import SQLitePositionStorageService
from eventrental.service.position_storage_service import PositionStorageService
from eventrental.web.event_rental_web_server import EventRentalWebServer
from eventrental.web.fastapi_event_rental_web_server import FastAPIEventRentalWebServer

DATABASE_PATH = Path("data") / "eventrental.db"


class EventRentalModule:
    """Композиційний корінь: одне з'єднання SQLite, єдиний сервіс сховища й вебсервер."""

    def __init__(self, database_path: str | Path = DATABASE_PATH,
                 connection: sqlite3.Connection | None = None):
        self._database_path = Path(database_path)
        self._connection = connection
        self._position_storage_service: PositionStorageService | None = None
        self._web_server: EventRentalWebServer | None = None

    def connection(self) -> sqlite3.Connection:
        if self._connection is None:
            try:
                self._connection = sqlite3.connect(self._database_path, check_same_thread=False)
            except sqlite3.Error as error:
                raise RuntimeError("Не вдалося відкрити базу даних SQLite.") from error
        return self._connection

    def position_storage_service(self) -> PositionStorageService:
        if self._position_storage_service is None:
            self._position_storage_service = SQLitePositionStorageService(self.connection())
        return self._position_storage_service

    def web_server(self) -> EventRentalWebServer:
        if self._web_server is None:
            self._web_server = FastAPIEventRentalWebServer()
        return self._web_server
