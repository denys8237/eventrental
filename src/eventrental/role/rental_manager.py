from eventrental.model.rental_participant import RentalParticipant
from eventrental.service.operation_result import OperationResult


class RentalManager(RentalParticipant):
    def __init__(self, participant_id, name, availability_service, equipment_set_service, damage_service):
        super().__init__(participant_id, name)
        self.availability_service = availability_service
        self.equipment_set_service = equipment_set_service
        self.damage_service = damage_service

    def check_availability(self, request): return self.availability_service.check_availability(request)
    def form_equipment_set(self, request): return self.equipment_set_service.form_set(request)
    def report_damage(self, request, item_id, description):
        return self.damage_service.report_damage(request, item_id, description)
    def complete_return(self, request): return self.equipment_set_service.complete_return(request)
    def complete_return_with_inspection(self, request, healthy_item_id):
        inspected = self.damage_service.mark_item_inspected(request, healthy_item_id)
        if not inspected.is_success():
            return inspected
        returned = self.equipment_set_service.complete_return(request)
        if returned.is_success():
            return OperationResult.success(
                f"{inspected.message} Повернення завершено. Стан: {request.status}."
            )
        return returned
    def get_role_name(self): return "RentalManager"
