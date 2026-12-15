from __future__ import annotations

from pathlib import Path
import errno
import sqlite3
import socket

import uvicorn

from eventrental.controller.event_rental_controller import EventRentalController
from eventrental.model.event import Event
from eventrental.model.rental_request import RentalRequest
from eventrental.service.sqlite_position_storage import SQLitePositionStorageService
from eventrental.view.event_rental_web_view import EventRentalWebView
from eventrental.web.fastapi_event_rental_web_server import FastAPIEventRentalWebServer


def create_app(db_path: str | Path = "data/eventrental.db"):
    storage = SQLitePositionStorageService(db_path)
    storage.prepare_current_data_set()
    request = RentalRequest(Event("Корпоративна конференція"), storage)
    controller = EventRentalController(request, EventRentalWebView())
    server = FastAPIEventRentalWebServer(controller)
    return server.app


def run() -> None:
    probe = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    try:
        probe.bind(("127.0.0.1", 8080))
    except OSError as exc:
        probe.close()
        raise SystemExit(report_failure(exc)) from exc
    finally:
        if probe.fileno() != -1:
            probe.close()

    try:
        app = create_app()
        print("Вебсервер запущено: http://localhost:8080/")
        uvicorn.run(app, host="127.0.0.1", port=8080)
    except Exception as exc:
        raise SystemExit(report_failure(exc)) from exc


def failure_message(failure: BaseException) -> str:
    causes = []
    current = failure
    while current is not None and current not in causes:
        causes.append(current)
        current = current.__cause__ or current.__context__
    if any(_is_port_in_use(cause) for cause in causes):
        return "Порт 8080 зайнятий."
    if any(isinstance(cause, sqlite3.Error) for cause in causes):
        return "Не вдалося відкрити або підготувати базу даних SQLite."
    return "Не вдалося запустити вебсервер."


def report_failure(failure: BaseException) -> int:
    message = failure_message(failure)
    print(f"ВІДМОВА: {message}")
    return 1 if message == "Порт 8080 зайнятий." else 2


def _is_port_in_use(error: BaseException) -> bool:
    if not isinstance(error, OSError):
        return False
    return (
        error.errno == errno.EADDRINUSE
        or getattr(error, "winerror", None) == 10048
        or "address already in use" in str(error).lower()
        or "only one usage of each socket address" in str(error).lower()
    )
