from __future__ import annotations

import errno
import sqlite3
import sys
import threading
from datetime import date, timedelta
from pathlib import Path

from eventrental.controller.event_rental_controller import EventRentalController
from eventrental.di.event_rental_module import EventRentalModule
from eventrental.di.module_rental_request_factory import ModuleRentalRequestFactory
from eventrental.model.event import Event
from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.view.event_rental_web_view import EventRentalWebView

PORT = 8080
_PORT_IN_USE_ERRNOS = {errno.EADDRINUSE, errno.EACCES, 10048, 10013}


def main() -> int:
    """Точка складання та входу локального вебзастосунку EventRental."""
    connection = None
    server = None
    try:
        Path("data").mkdir(parents=True, exist_ok=True)
        module = EventRentalModule()
        connection = module.connection()
        storage = module.position_storage_service()
        storage.prepare_current_data_set()
        server = module.web_server()

        event = Event("Корпоративна конференція", "Київ", date.today() + timedelta(days=30))
        request = ModuleRentalRequestFactory(module).create(event)
        _ensure_loaded(request.read_positions())
        view = EventRentalWebView()
        controller = EventRentalController(request, view)
        server.start(controller, PORT)
        _ensure_loaded(request.read_positions())
        print("Вебсервер запущено: http://localhost:8080/", flush=True)
    except Exception as failure:  # noqa: BLE001 - будь-яка відмова запуску має українське пояснення
        report_failure(failure_message(failure))
        _stop_and_close(server, connection)
        return 1

    stopped = threading.Event()
    try:
        while not stopped.wait(0.5):
            pass
    except KeyboardInterrupt:
        pass
    finally:
        _stop_and_close(server, connection)
    return 0


def report_failure(message: str) -> int:
    print(f"ВІДМОВА: {message}", flush=True)
    return 1


def failure_message(failure: BaseException) -> str:
    if _has_cause(failure, _is_bind_error):
        return "Порт 8080 зайнятий."
    if _has_cause(failure, lambda cause: isinstance(cause, sqlite3.Error)):
        return "Не вдалося відкрити або підготувати базу даних SQLite."
    return "Не вдалося запустити вебсервер."


def _is_bind_error(cause: BaseException) -> bool:
    return isinstance(cause, OSError) and not isinstance(cause, sqlite3.Error) and (
        cause.errno in _PORT_IN_USE_ERRNOS
        or getattr(cause, "winerror", None) in _PORT_IN_USE_ERRNOS)


def _has_cause(failure: BaseException, predicate) -> bool:
    seen = set()
    cause = failure
    while cause is not None and id(cause) not in seen:
        if predicate(cause):
            return True
        seen.add(id(cause))
        cause = cause.__cause__ or cause.__context__
    return False


def _ensure_loaded(result: RentalRequestResult) -> None:
    if result.kind != RentalRequestResult.Kind.READ_SUCCESS:
        raise RuntimeError("Не вдалося завантажити позиції зі сховища.")


def _stop_and_close(server, connection) -> None:
    if server is not None:
        try:
            server.stop()
        except Exception:  # noqa: BLE001
            print("ВІДМОВА: Не вдалося зупинити вебсервер.", flush=True)
    if connection is not None:
        try:
            connection.close()
        except sqlite3.Error:
            print("ВІДМОВА: Не вдалося закрити SQLite-з'єднання.", flush=True)


def run() -> None:
    sys.exit(main())


if __name__ == "__main__":
    run()
