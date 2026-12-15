from eventrental.model.rental_participant import RentalParticipant


class Organizer(RentalParticipant):
    def __init__(self, participant_id, name, rental_request_service, availability_service):
        super().__init__(participant_id, name)
        self.rental_request_service = rental_request_service
        self.availability_service = availability_service

    def create_request(self, event): return self.rental_request_service.create_request(event)
    def add_position(self, request, equipment_id, quantity):
        return self.rental_request_service.add_position(request, equipment_id, quantity)
    def check_availability(self, request): return self.availability_service.check_availability(request)
    def get_role_name(self): return "Organizer"
