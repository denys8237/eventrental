from __future__ import annotations

from typing import Any

from eventrental.model.request_position import RequestPosition
from eventrental.view.event_rental_web_response import EventRentalWebResponse


class EventRentalController:
    """Передає розпізнані значення запиту моделі й результат моделі вигляду."""

    def __init__(self, rental_request, view):
        self._rental_request = rental_request
        self._view = view

    def read(self) -> EventRentalWebResponse:
        return self._view.read(self._rental_request.read_positions())

    def create(self, equipment_code: Any, equipment_name: Any, requested_quantity: Any,
               availability_status: Any) -> EventRentalWebResponse:
        position = RequestPosition.from_request_values(
            equipment_code, equipment_name, requested_quantity, availability_status)
        return self._view.mutation(self._rental_request.add_request_position(position))

    def update(self, path_code: str, body_code: Any, body_code_present: bool, equipment_name: Any,
               requested_quantity: Any, availability_status: Any) -> EventRentalWebResponse:
        code = body_code if body_code_present else path_code
        position = RequestPosition.from_request_values(
            code, equipment_name, requested_quantity, availability_status, body_code_present)
        return self._view.mutation(self._rental_request.update_request_position(path_code, position))

    def delete(self, equipment_code: str) -> EventRentalWebResponse:
        return self._view.mutation(self._rental_request.remove_request_position(equipment_code))

    def malformed_request(self) -> EventRentalWebResponse:
        return self._view.malformed_request()

    def internal_server_error(self) -> EventRentalWebResponse:
        return self._view.internal_server_error()
