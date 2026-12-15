from eventrental.state.rental_request_state import RentalRequestState


class CompletedState(RentalRequestState):
    def form_equipment_set(self, request): raise RuntimeError("Заявка вже завершена.")
    def start_installation(self, request): raise RuntimeError("Заявка вже завершена.")
    def complete_installation(self, request): raise RuntimeError("Заявка вже завершена.")
    def start_dismantling(self, request): raise RuntimeError("Заявка вже завершена.")
    def complete_return(self, request): raise RuntimeError("Заявка вже завершена.")
