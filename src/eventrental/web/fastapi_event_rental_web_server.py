from __future__ import annotations

import json
import socket
import sys
import threading
from pathlib import Path

import uvicorn
from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
from fastapi.staticfiles import StaticFiles

from eventrental.view.event_rental_web_response import EventRentalWebResponse
from eventrental.web.event_rental_web_server import EventRentalWebServer

STATIC_DIRECTORY = Path(__file__).resolve().parent.parent / "static"


class FastAPIEventRentalWebServer(EventRentalWebServer):
    """FastAPI-адаптер HTTP/JSON для MVC-контролера (заміна Javalin-адаптера)."""

    def __init__(self):
        self._controller = None
        self._server: uvicorn.Server | None = None
        self._thread: threading.Thread | None = None
        self._sockets: list[socket.socket] = []

    def create_app(self, controller) -> FastAPI:
        """Створює ASGI-застосунок з маршрутами й статичною сторінкою для контролера."""
        self._controller = controller
        app = FastAPI(openapi_url=None, docs_url=None, redoc_url=None)

        @app.get("/api/EventRental")
        def read_positions():
            return self._write(self._guarded(lambda: self._controller.read()))

        @app.post("/api/EventRental")
        async def create_position(request: Request):
            body = await self._read_object(request)
            return self._write(self._guarded(lambda: self._handle_mutation(body, None)))

        @app.put("/api/EventRental/{equipment_code:path}")
        async def update_position(equipment_code: str, request: Request):
            body = await self._read_object(request)
            return self._write(self._guarded(lambda: self._handle_mutation(body, equipment_code)))

        @app.delete("/api/EventRental/{equipment_code:path}")
        def delete_position(equipment_code: str):
            return self._write(self._guarded(lambda: self._controller.delete(equipment_code)))

        app.mount("/", StaticFiles(directory=STATIC_DIRECTORY, html=True), name="static")
        return app

    def start(self, controller, port: int) -> None:
        app = self.create_app(controller)
        self._sockets = self._bind(port)
        config = uvicorn.Config(app, log_level="warning", lifespan="off")
        self._server = uvicorn.Server(config)
        self._thread = threading.Thread(
            target=self._server.run, kwargs={"sockets": self._sockets},
            name="eventrental-web-server")
        self._thread.start()
        while not self._server.started and self._thread.is_alive():
            self._thread.join(0.05)
        if not self._server.started:
            self.stop()
            raise RuntimeError("Не вдалося запустити вебсервер.")

    @staticmethod
    def _bind(port: int) -> list[socket.socket]:
        """Слухає всі адреси IPv4 і, якщо є, IPv6 (як Javalin/Jetty); зайнятий порт дає OSError."""
        addresses = [(socket.AF_INET, ("0.0.0.0", port))]
        if socket.has_ipv6:
            addresses.append((socket.AF_INET6, ("::", port)))
        listeners: list[socket.socket] = []
        try:
            for family, address in addresses:
                listener = socket.socket(family, socket.SOCK_STREAM)
                listeners.append(listener)
                if sys.platform != "win32":
                    listener.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
                if family == socket.AF_INET6:
                    listener.setsockopt(socket.IPPROTO_IPV6, socket.IPV6_V6ONLY, 1)
                try:
                    listener.bind(address)
                except OSError:
                    if family == socket.AF_INET6 and len(listeners) > 1:
                        listeners.pop().close()  # IPv6 недоступний: достатньо IPv4, як і раніше
                        continue
                    raise
                listener.listen(128)
        except OSError:
            for listener in listeners:
                listener.close()
            raise
        return listeners

    def stop(self) -> None:
        if self._server is not None:
            self._server.should_exit = True
        if self._thread is not None:
            self._thread.join()
        for listener in self._sockets:
            listener.close()
        self._server = None
        self._thread = None
        self._sockets = []

    def _handle_mutation(self, body, path_code: str | None) -> EventRentalWebResponse:
        if body is None:
            return self._controller.malformed_request()
        code = self._value(body, "equipmentCode")
        name = self._value(body, "equipmentName")
        quantity = self._value(body, "requestedQuantity")
        availability = self._value(body, "availabilityStatus")
        if path_code is not None:
            return self._controller.update(path_code, code, "equipmentCode" in body,
                                           name, quantity, availability)
        return self._controller.create(code, name, quantity, availability)

    def _guarded(self, action) -> EventRentalWebResponse:
        try:
            return action()
        except Exception:
            return self._controller.internal_server_error()

    @staticmethod
    async def _read_object(request: Request) -> dict | None:
        """Повертає JSON-об'єкт тіла або None для порожнього, неправильного чи не-об'єктного тіла."""
        raw = await request.body()
        try:
            text = raw.decode("utf-8")
            if not text.strip():
                return None
            node = json.loads(text, parse_constant=_reject_constant)
        except (UnicodeDecodeError, ValueError):
            return None
        return node if isinstance(node, dict) else None

    @staticmethod
    def _value(body: dict, field: str):
        return body.get(field)

    @staticmethod
    def _write(response: EventRentalWebResponse) -> JSONResponse:
        return JSONResponse(status_code=response.status_code, content=response.data)


def _reject_constant(name: str):
    raise ValueError(f"Недопустиме значення JSON: {name}")
