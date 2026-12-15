from __future__ import annotations

from pathlib import Path
from typing import Any

from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
from fastapi.staticfiles import StaticFiles


class FastAPIEventRentalWebServer:
    def __init__(self, controller):
        self.controller = controller
        self.app = FastAPI()
        self._configure_routes()

    def _configure_routes(self) -> None:
        static_dir = Path(__file__).resolve().parent.parent / "static"
        @self.app.exception_handler(Exception)
        async def unexpected_error(request: Request, exc: Exception):
            status, body = self.controller.internal_server_error()
            return JSONResponse(status_code=status, content=body)

        @self.app.get("/api/EventRental")
        async def read_positions():
            status, body = self.controller.read()
            return JSONResponse(status_code=status, content=body)

        @self.app.post("/api/EventRental")
        async def create_position(request: Request):
            body = await self._read_object(request)
            if body is None:
                status, data = self.controller.malformed_request()
                return JSONResponse(status_code=status, content=data)
            status, data = self.controller.create(
                body.get("equipmentCode"),
                body.get("equipmentName"),
                body.get("requestedQuantity"),
                body.get("availabilityStatus"),
            )
            return JSONResponse(status_code=status, content=data)

        @self.app.put("/api/EventRental/{equipment_code}")
        async def update_position(equipment_code: str, request: Request):
            body = await self._read_object(request)
            if body is None:
                status, data = self.controller.malformed_request()
                return JSONResponse(status_code=status, content=data)
            present = "equipmentCode" in body
            status, data = self.controller.update(
                equipment_code,
                body.get("equipmentCode"),
                present,
                body.get("equipmentName"),
                body.get("requestedQuantity"),
                body.get("availabilityStatus"),
            )
            return JSONResponse(status_code=status, content=data)

        @self.app.delete("/api/EventRental/{equipment_code}")
        async def delete_position(equipment_code: str):
            status, body = self.controller.delete(equipment_code)
            return JSONResponse(status_code=status, content=body)

        static_dir = Path(__file__).resolve().parent.parent / "static"
        self.app.mount("/", StaticFiles(directory=static_dir, html=True), name="static")

    async def _read_object(self, request: Request) -> dict[str, Any] | None:
        try:
            body = await request.json()
            return body if isinstance(body, dict) else None
        except Exception:
            return None
