from __future__ import annotations

from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.service.operation_result import OperationResult


class InstallationService:
    """Сервіс монтажу, завершення монтажу та демонтажу."""

    def start_installation(self, request) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        try:
            if not request.state.can_start_installation():
                return OperationResult.failure(
                    "Початок монтажу відхилено. Причина: монтаж неможливий "
                    f"у поточному стані заявки. Поточний стан: {request.status}.")
            request.state.start_installation(request)
            if request.equipment_set is not None:
                for item in request.equipment_set.items:
                    item.status = EquipmentItemStatus.IN_USE
            return OperationResult.success("Монтаж розпочато.")
        except (ValueError, RuntimeError) as error:
            return OperationResult.failure(str(error))

    def complete_installation(self, request) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        try:
            if not request.state.can_complete_installation():
                return OperationResult.failure("Завершити монтаж неможливо.")
            request.state.complete_installation(request)
            return OperationResult.success("Монтаж завершено.")
        except (ValueError, RuntimeError) as error:
            return OperationResult.failure(str(error))

    def start_dismantling(self, request) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        try:
            if not request.state.can_start_dismantling():
                return OperationResult.failure("Демонтаж неможливий до завершення монтажу.")
            request.state.start_dismantling(request)
            return OperationResult.success("Демонтаж виконано. Очікується перевірка повернення.")
        except (ValueError, RuntimeError) as error:
            return OperationResult.failure(str(error))
