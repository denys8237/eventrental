from eventrental.model.rental_request_result import ResultKind
from eventrental.view.event_rental_web_response import EventRentalWebResponse


class EventRentalWebView:
    def read(self, result):
        if result.kind != ResultKind.READ_SUCCESS:
            return self._message(500, "Не вдалося прочитати дані.")
        return EventRentalWebResponse(200, {
            "positions": [
                {
                    "equipmentCode": position.equipment_code,
                    "equipmentName": position.equipment_name,
                    "requestedQuantity": position.requested_quantity,
                    "availabilityStatus": getattr(
                        position.availability_status, "value", position.availability_status
                    ),
                }
                for position in result.positions
            ]
        })

    def mutation(self, result):
        if result.kind == ResultKind.POSITION_ADDED:
            return self._message(201, result.message)
        if result.kind in (ResultKind.POSITION_UPDATED, ResultKind.POSITION_DELETED):
            return self._message(200, result.message)
        if result.kind == ResultKind.VALIDATION_FAILURE:
            return self._message(400, result.message)
        if result.kind == ResultKind.NOT_FOUND:
            return self._message(404, result.message)
        if result.kind == ResultKind.STATE_CHANGE_FORBIDDEN:
            return self._message(409, result.message)
        return self._message(500, "Не вдалося змінити дані.")

    def malformed_request(self):
        return self._message(400, "Некоректне JSON-тіло запиту.")

    def internal_server_error(self):
        return self._message(500, "Сталася неочікувана помилка сервера.")

    @staticmethod
    def _message(status, message):
        return EventRentalWebResponse(status, {"message": message})
