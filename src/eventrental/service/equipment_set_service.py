from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.equipment_set import EquipmentSet
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.equipment_set_ready_state import EquipmentSetReadyState
from eventrental.service.operation_result import OperationResult


class EquipmentSetService:
    def __init__(self, equipment_repository, request_repository, availability_service):
        self.equipment_repository = equipment_repository
        self.request_repository = request_repository
        self.availability_service = availability_service

    def form_set(self, request):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_form_equipment_set():
            return OperationResult.failure("Комплект у поточному стані сформувати неможливо.")
        if not request.positions:
            return OperationResult.failure("Заявка не містить позицій.")
        equipment_ids, item_ids = set(), set()
        for position in request.positions:
            equipment = position.equipment
            if equipment.equipment_id in equipment_ids:
                return OperationResult.failure(
                    f"Заявка містить дубльовану позицію обладнання: {equipment.name}"
                )
            equipment_ids.add(equipment.equipment_id)
            for item in equipment.items:
                if item.status == EquipmentItemStatus.AVAILABLE:
                    if item.item_id in item_ids:
                        return OperationResult.failure(
                            f"Каталог містить дубльований ідентифікатор одиниці: {item.item_id}"
                        )
                    item_ids.add(item.item_id)
        availability = self.availability_service.check_availability(request)
        for position in request.positions:
            if availability.get(position.equipment.equipment_id, 0) < position.requested_quantity:
                return OperationResult.failure(
                    f"Недостатньо доступного обладнання: {position.equipment.name}"
                )

        equipment_set = EquipmentSet(request)
        assigned_counts = {}
        for position in request.positions:
            assigned = 0
            for item in sorted(position.equipment.items, key=lambda value: value.item_id):
                if assigned >= position.requested_quantity:
                    break
                if item.status != EquipmentItemStatus.AVAILABLE:
                    continue
                reserved_elsewhere = any(
                    other.request_id != request.request_id
                    and other.equipment_set is not None
                    and other.event.event_date == request.event.event_date
                    and item in other.equipment_set.items
                    for other in self.request_repository.find_all()
                )
                if not reserved_elsewhere:
                    item.set_status(EquipmentItemStatus.RESERVED)
                    item.set_assigned_request_id(request.request_id)
                    equipment_set.add_item(item)
                    assigned += 1
            assigned_counts[position.equipment.equipment_id] = assigned
        for position in request.positions:
            assigned = assigned_counts.get(position.equipment.equipment_id, 0)
            if assigned < position.requested_quantity:
                for item in equipment_set.items:
                    if item.status == EquipmentItemStatus.RESERVED:
                        item.set_status(EquipmentItemStatus.AVAILABLE)
                    item.set_assigned_request_id(None)
                return OperationResult.failure(
                    f"Не вдалося призначити повну кількість: {position.equipment.name}"
                )
        request.set_equipment_set(equipment_set)
        request.set_status(RentalRequestStatus.EQUIPMENT_SET_READY)
        request.set_state(EquipmentSetReadyState())
        self.request_repository.save(request)
        return OperationResult.success("Комплект успішно сформовано.")

    def complete_return(self, request):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_complete_return():
            return OperationResult.failure("Повернення неможливе в поточному стані заявки.")
        if request.equipment_set is None:
            return OperationResult.failure("У заявці немає комплекту.")
        equipment_set = request.equipment_set
        if (not equipment_set.is_all_items_inspected()
                or len(equipment_set.get_return_inspections()) != len(equipment_set.items)):
            return OperationResult.failure("Не всі одиниці комплекту перевірені.")
        for item in equipment_set.items:
            if item.status != EquipmentItemStatus.DAMAGED:
                item.set_status(EquipmentItemStatus.AVAILABLE)
            item.set_assigned_request_id(None)
        equipment_set.inspection_completed = True
        request.state.complete_return(request)
        self.request_repository.save(request)
        return OperationResult.success("Повернення підтверджено. Заявка завершена.")
