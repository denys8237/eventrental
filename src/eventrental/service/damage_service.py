from __future__ import annotations

from eventrental.model.damage_report import DamageReport
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.return_inspection import ReturnInspection
from eventrental.service.operation_result import OperationResult


class DamageService:
    """Реєструє пошкодження конкретної одиниці комплекту."""

    def __init__(self, equipment_repository):
        self._equipment_repository = equipment_repository

    def report_damage(self, request, item_id: str, description: str) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_report_damage():
            return OperationResult.failure("Пошкодження можна фіксувати лише після демонтажу.")
        if not isinstance(description, str) or not description.strip():
            return OperationResult.failure("Опис пошкодження не може бути порожнім.")
        if request.equipment_set is None:
            return OperationResult.failure("У заявці немає комплекту.")
        selected = None
        for item in request.equipment_set.items:
            if item.item_id == item_id:
                selected = item
        if selected is None:
            return OperationResult.failure("Одиниця не належить комплекту цієї заявки.")
        try:
            report = DamageReport(request, selected, description)
            for existing in request.damage_reports:
                if existing.item.item_id == item_id:
                    return OperationResult.failure("Повторний звіт пошкодження для одиниці заборонено.")
            selected.status = EquipmentItemStatus.DAMAGED
            selected.damage_report = report
            request.add_damage_report(report)
            inspection = ReturnInspection(item_id, ReturnInspection.Result.DAMAGED, report)
            request.equipment_set.add_return_inspection(inspection)
            request.add_return_inspection(inspection)
            return OperationResult.success(
                f"Пошкодження зареєстровано для одиниці {item_id}. Опис: {description}.")
        except (ValueError, RuntimeError) as error:
            return OperationResult.failure(str(error))

    def mark_item_inspected(self, request, item_id: str) -> OperationResult:
        if request is None or request.equipment_set is None:
            return OperationResult.failure("Заявку або комплект не знайдено.")
        if not request.state.can_report_damage():
            return OperationResult.failure("Перевірка неможлива в поточному стані.")
        for item in request.equipment_set.items:
            if item.item_id == item_id:
                try:
                    inspection = ReturnInspection(item_id, ReturnInspection.Result.HEALTHY, None)
                    request.equipment_set.add_return_inspection(inspection)
                    request.add_return_inspection(inspection)
                except (ValueError, RuntimeError) as error:
                    return OperationResult.failure(str(error))
                return OperationResult.success(f"Одиницю {item_id} перевірено.")
        return OperationResult.failure("Одиниця не належить комплекту цієї заявки.")
