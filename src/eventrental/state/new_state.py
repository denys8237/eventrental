from eventrental.state.rental_request_state import RentalRequestState


class NewState(RentalRequestState):
    def can_form_equipment_set(self): return True
    def form_equipment_set(self, request): raise RuntimeError("Комплект потрібно сформувати через EquipmentSetService.")
    def start_installation(self, request): raise RuntimeError("Монтаж неможливий до формування комплекту.")
    def complete_installation(self, request): raise RuntimeError("Монтаж ще не розпочато.")
    def start_dismantling(self, request): raise RuntimeError("Демонтаж неможливий до монтажу.")
    def complete_return(self, request): raise RuntimeError("Повернення неможливе до демонтажу.")
