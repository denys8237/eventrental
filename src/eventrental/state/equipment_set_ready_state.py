from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.rental_request_state import RentalRequestState


class EquipmentSetReadyState(RentalRequestState):
    def can_start_installation(self): return True
    def start_installation(self, request):
        request.set_status(RentalRequestStatus.INSTALLATION_IN_PROGRESS)
        from eventrental.state.installation_state import InstallationState
        request.set_state(InstallationState())
    def form_equipment_set(self, request): raise RuntimeError("Комплект уже сформовано.")
    def complete_installation(self, request): raise RuntimeError("Спочатку потрібно почати монтаж.")
    def start_dismantling(self, request): raise RuntimeError("Спочатку потрібно виконати монтаж.")
    def complete_return(self, request): raise RuntimeError("Повернення неможливе до демонтажу.")
