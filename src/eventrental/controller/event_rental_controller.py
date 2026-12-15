from eventrental.model.request_position import RequestPosition


class EventRentalController:
    def __init__(self, rental_request, view):
        self.rental_request = rental_request
        self.view = view

    def read(self):
        return self.view.read(self.rental_request.read_positions())

    def create(self, code, name, quantity, availability):
        position = RequestPosition.from_request_values(code, name, quantity, availability)
        return self.view.mutation(self.rental_request.add_request_position(position))

    def update(self, path_code, body_code, body_code_present, name, quantity, availability):
        code = body_code if body_code_present else path_code
        position = RequestPosition.from_request_values(
            code, name, quantity, availability, body_code_present
        )
        return self.view.mutation(self.rental_request.update_request_position(path_code, position))

    def delete(self, equipment_code):
        return self.view.mutation(self.rental_request.remove_request_position(equipment_code))

    def malformed_request(self):
        return self.view.malformed_request()

    def internal_server_error(self):
        return self.view.internal_server_error()
