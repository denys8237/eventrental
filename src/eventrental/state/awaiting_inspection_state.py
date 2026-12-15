from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.rental_request_state import RentalRequestState


class AwaitingInspectionState(RentalRequestState):
    def can_report_damage(self): return True
    def can_complete_return(self): return True
    def form_equipment_set(self, request): raise RuntimeError("Комплект уже сформовано.")
    def start_installation(self, request): raise RuntimeError("Монтаж уже завершено.")
    def complete_installation(self, request): raise RuntimeError("Монтаж уже завершено.")
    def start_dismantling(self, request): raise RuntimeError("Демонтаж уже виконано.")
    def complete_return(self, request):
        request.set_status(RentalRequestStatus.COMPLETED)
        from eventrental.state.completed_state import CompletedState
        request.set_state(CompletedState())
