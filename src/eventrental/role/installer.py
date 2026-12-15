from eventrental.model.rental_participant import RentalParticipant


class Installer(RentalParticipant):
    def __init__(self, participant_id, name, installation_service, availability_service):
        super().__init__(participant_id, name)
        self.installation_service = installation_service
        self.availability_service = availability_service

    def start_installation(self, request): return self.installation_service.start_installation(request)
    def complete_installation(self, request): return self.installation_service.complete_installation(request)
    def start_dismantling(self, request): return self.installation_service.start_dismantling(request)
    def check_availability(self, request): return self.availability_service.check_availability(request)
    def get_role_name(self): return "Installer"
