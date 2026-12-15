from __future__ import annotations

from pathlib import Path
import socket
import sys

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
    except OSError:
        probe.close()
        print("ВІДМОВА: Порт 8080 зайнятий.", file=sys.stderr)
        raise SystemExit(1)
    finally:
        if probe.fileno() != -1:
            probe.close()

    app = create_app()
    try:
        print("Вебсервер запущено: http://localhost:8080/")
        uvicorn.run(app, host="127.0.0.1", port=8080)
    except Exception:
        print("ВІДМОВА: Порт 8080 зайнятий.", file=sys.stderr)
        raise SystemExit(1)
