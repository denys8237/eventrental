from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.service.operation_result import OperationResult


class InstallationService:
    def start_installation(self, request):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_start_installation():
            return OperationResult.failure(
                "Початок монтажу відхилено. Причина: монтаж неможливий "
                f"у поточному стані заявки. Поточний стан: {request.status}."
            )
        try:
            request.state.start_installation(request)
            if request.equipment_set is not None:
                for item in request.equipment_set.items:
                    item.set_status(EquipmentItemStatus.IN_USE)
            return OperationResult.success("Монтаж розпочато.")
        except RuntimeError as exc:
            return OperationResult.failure(str(exc))

    def complete_installation(self, request):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_complete_installation():
            return OperationResult.failure("Завершити монтаж неможливо.")
        try:
            request.state.complete_installation(request)
            return OperationResult.success("Монтаж завершено.")
        except RuntimeError as exc:
            return OperationResult.failure(str(exc))

    def start_dismantling(self, request):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_start_dismantling():
            return OperationResult.failure("Демонтаж неможливий до завершення монтажу.")
        try:
            request.state.start_dismantling(request)
            return OperationResult.success("Демонтаж виконано. Очікується перевірка повернення.")
        except RuntimeError as exc:
            return OperationResult.failure(str(exc))
