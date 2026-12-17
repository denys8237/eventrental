from __future__ import annotations

from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.equipment_set import EquipmentSet
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.service.operation_result import OperationResult
from eventrental.state.equipment_set_ready_state import EquipmentSetReadyState


class EquipmentSetService:
    """Формує комплект і підтверджує повернення."""

    def __init__(self, equipment_repository, request_repository, availability_service):
        self._equipment_repository = equipment_repository
        self._request_repository = request_repository
        self._availability_service = availability_service

    def form_set(self, request) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_form_equipment_set():
            return OperationResult.failure("Комплект у поточному стані сформувати неможливо.")
        if not request.positions:
            return OperationResult.failure("Заявка не містить позицій.")
        equipment_ids: set[str] = set()
        item_ids: set[str] = set()
        for position in request.positions:
            equipment = position.equipment
            if equipment.id in equipment_ids:
                return OperationResult.failure(
                    f"Заявка містить дубльовану позицію обладнання: {equipment.name}")
            equipment_ids.add(equipment.id)
            for item in equipment.items:
                if item.status == EquipmentItemStatus.AVAILABLE:
                    if item.item_id in item_ids:
                        return OperationResult.failure(
                            f"Каталог містить дубльований ідентифікатор одиниці: {item.item_id}")
                    item_ids.add(item.item_id)
        availability = self._availability_service.check_availability(request)
        for position in request.positions:
            if availability.get(position.equipment.id, 0) < position.requested_quantity:
                return OperationResult.failure(
                    f"Недостатньо доступного обладнання: {position.equipment.name}")
        equipment_set = EquipmentSet(request)
        assigned_counts: dict[str, int] = {}
        for position in request.positions:
            count = 0
            for item in sorted(position.equipment.items, key=lambda value: value.item_id):
                if count >= position.requested_quantity:
                    break
                if item.status != EquipmentItemStatus.AVAILABLE:
                    continue
                reserved_by_other_request = False
                for other in self._request_repository.find_all():
                    if other.id == request.id or other.equipment_set is None:
                        continue
                    if (other.event.event_date == request.event.event_date
                            and any(value is item for value in other.equipment_set.items)):
                        reserved_by_other_request = True
                if not reserved_by_other_request:
                    item.status = EquipmentItemStatus.RESERVED
                    item.assigned_request_id = request.id
                    equipment_set.add_item(item)
                    count += 1
            assigned_counts[position.equipment.id] = count
        for position in request.positions:
            if assigned_counts.get(position.equipment.id, 0) < position.requested_quantity:
                for item in equipment_set.items:
                    if item.status == EquipmentItemStatus.RESERVED:
                        item.status = EquipmentItemStatus.AVAILABLE
                    item.assigned_request_id = None
                return OperationResult.failure(
                    f"Не вдалося призначити повну кількість: {position.equipment.name}")
        request.equipment_set = equipment_set
        request.status = RentalRequestStatus.EQUIPMENT_SET_READY
        request.state = EquipmentSetReadyState()
        self._request_repository.save(request)
        return OperationResult.success("Комплект успішно сформовано.")

    def complete_return(self, request) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_complete_return():
            return OperationResult.failure("Повернення неможливе в поточному стані заявки.")
        if request.equipment_set is None:
            return OperationResult.failure("У заявці немає комплекту.")
        equipment_set = request.equipment_set
        if (not equipment_set.is_all_items_inspected()
                or len(equipment_set.return_inspections) != len(equipment_set.items)):
            return OperationResult.failure("Не всі одиниці комплекту перевірені.")
        for item in equipment_set.items:
            if item.status != EquipmentItemStatus.DAMAGED:
                item.status = EquipmentItemStatus.AVAILABLE
            item.assigned_request_id = None
        equipment_set.inspection_completed = True
        request.state.complete_return(request)
        self._request_repository.save(request)
        return OperationResult.success("Повернення підтверджено. Заявка завершена.")
