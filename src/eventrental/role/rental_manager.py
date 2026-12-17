from __future__ import annotations

from eventrental.model.rental_participant import RentalParticipant
from eventrental.service.i_equipment_availability import IEquipmentAvailability
from eventrental.service.operation_result import OperationResult


class RentalManager(RentalParticipant, IEquipmentAvailability):
    """Роль Менеджера прокату."""

    def __init__(self, id: str, name: str, availability_service, equipment_set_service,
                 damage_service):
        super().__init__(id, name)
        self._availability_service = availability_service
        self._equipment_set_service = equipment_set_service
        self._damage_service = damage_service

    def check_availability(self, request) -> dict[str, int]:
        return self._availability_service.check_availability(request)

    def form_equipment_set(self, request) -> OperationResult:
        return self._equipment_set_service.form_set(request)

    def report_damage(self, request, item_id: str, description: str) -> OperationResult:
        return self._damage_service.report_damage(request, item_id, description)

    def complete_return(self, request) -> OperationResult:
        return self._equipment_set_service.complete_return(request)

    def complete_return_with_inspection(self, request, healthy_item_id: str) -> OperationResult:
        inspected = self._damage_service.mark_item_inspected(request, healthy_item_id)
        if not inspected.is_success():
            return inspected
        returned = self._equipment_set_service.complete_return(request)
        if returned.is_success():
            return OperationResult.success(
                f"{inspected.message} Повернення завершено. Стан: {request.status}.")
        return returned

    @property
    def role_name(self) -> str:
        return "RentalManager"
