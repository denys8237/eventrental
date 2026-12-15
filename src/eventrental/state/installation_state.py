from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.rental_request_state import RentalRequestState


class InstallationState(RentalRequestState):
    def __init__(self):
        self.installation_completed = False

    def can_complete_installation(self): return not self.installation_completed
    def can_start_dismantling(self): return self.installation_completed
    def complete_installation(self, request): self.installation_completed = True
    def start_dismantling(self, request):
        if not self.installation_completed:
            raise RuntimeError("Спочатку потрібно завершити монтаж.")
        request.set_status(RentalRequestStatus.AWAITING_INSPECTION)
        from eventrental.state.awaiting_inspection_state import AwaitingInspectionState
        request.set_state(AwaitingInspectionState())
    def form_equipment_set(self, request): raise RuntimeError("Комплект уже сформовано.")
    def start_installation(self, request): raise RuntimeError("Монтаж уже розпочато.")
    def complete_return(self, request): raise RuntimeError("Спочатку потрібно провести демонтаж.")
