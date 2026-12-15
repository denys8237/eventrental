class RentalRequestState:
    def can_form_equipment_set(self): return False
    def can_start_installation(self): return False
    def can_complete_installation(self): return False
    def can_start_dismantling(self): return False
    def can_report_damage(self): return False
    def can_complete_return(self): return False

    def form_equipment_set(self, request): raise NotImplementedError
    def start_installation(self, request): raise NotImplementedError
    def complete_installation(self, request): raise NotImplementedError
    def start_dismantling(self, request): raise NotImplementedError
    def complete_return(self, request): raise NotImplementedError
