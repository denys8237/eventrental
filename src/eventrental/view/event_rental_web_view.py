from eventrental.model.rental_request_result import ResultKind


class EventRentalWebView:
    def read(self, result):
        if result.kind != ResultKind.READ_SUCCESS:
            return 500, {"message": "Не вдалося прочитати дані."}
        positions = [
            {
                "equipmentCode": position.equipment_code,
                "equipmentName": position.equipment_name,
                "requestedQuantity": position.requested_quantity,
                "availabilityStatus": position.availability_status.value,
            }
            for position in result.positions
        ]
        return 200, {"positions": positions}

    def mutation(self, result):
        if result.kind == ResultKind.POSITION_ADDED:
            return 201, {"message": result.message}
        if result.kind in (ResultKind.POSITION_UPDATED, ResultKind.POSITION_DELETED):
            return 200, {"message": result.message}
        if result.kind == ResultKind.VALIDATION_FAILURE:
            return 400, {"message": result.message}
        if result.kind == ResultKind.NOT_FOUND:
            return 404, {"message": result.message}
        if result.kind == ResultKind.STATE_CHANGE_FORBIDDEN:
            return 409, {"message": result.message}
        return 500, {"message": "Не вдалося змінити дані."}

    def malformed_request(self):
        return 400, {"message": "Некоректне JSON-тіло запиту."}

    def internal_server_error(self):
        return 500, {"message": "Сталася неочікувана помилка сервера."}
