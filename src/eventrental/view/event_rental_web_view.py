from __future__ import annotations

from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.view.event_rental_web_response import EventRentalWebResponse

Kind = RentalRequestResult.Kind


class EventRentalWebView:
    """Перетворює типізовані предметні результати на HTTP-відповіді."""

    def read(self, result: RentalRequestResult) -> EventRentalWebResponse:
        if result.kind != Kind.READ_SUCCESS:
            return self._message(500, "Не вдалося прочитати дані.")
        return EventRentalWebResponse(200, {
            "positions": [self._position_data(position) for position in result.positions]})

    def mutation(self, result: RentalRequestResult) -> EventRentalWebResponse:
        match result.kind:
            case Kind.POSITION_ADDED:
                return self._message(201, result.message)
            case Kind.POSITION_UPDATED | Kind.POSITION_DELETED:
                return self._message(200, result.message)
            case Kind.VALIDATION_FAILURE:
                return self._message(400, result.message)
            case Kind.NOT_FOUND:
                return self._message(404, result.message)
            case Kind.STATE_CHANGE_FORBIDDEN:
                return self._message(409, result.message)
            case _:
                return self._message(500, "Не вдалося змінити дані.")

    def malformed_request(self) -> EventRentalWebResponse:
        return self._message(400, "Некоректне JSON-тіло запиту.")

    def internal_server_error(self) -> EventRentalWebResponse:
        return self._message(500, "Сталася неочікувана помилка сервера.")

    @staticmethod
    def _position_data(position) -> dict:
        return {
            "equipmentCode": position.equipment.id,
            "equipmentName": position.equipment.name,
            "requestedQuantity": position.requested_quantity,
            "availabilityStatus": position.availability_status.name,
        }

    @staticmethod
    def _message(status: int, text: str) -> EventRentalWebResponse:
        return EventRentalWebResponse(status, {"message": text})
