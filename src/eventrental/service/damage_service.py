from eventrental.model.damage_report import DamageReport
from eventrental.model.equipment_item_status import EquipmentItemStatus
from eventrental.model.return_inspection import InspectionResult, ReturnInspection
from eventrental.service.operation_result import OperationResult


class DamageService:
    def __init__(self, equipment_repository):
        self.equipment_repository = equipment_repository

    def report_damage(self, request, item_id: str, description: str):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if not request.state.can_report_damage():
            return OperationResult.failure("Пошкодження можна фіксувати лише після демонтажу.")
        if not isinstance(description, str) or not description.strip():
            return OperationResult.failure("Опис пошкодження не може бути порожнім.")
        if request.equipment_set is None:
            return OperationResult.failure("У заявці немає комплекту.")
        item = next((value for value in request.equipment_set.items
                     if value.item_id == item_id), None)
        if item is None:
            return OperationResult.failure("Одиниця не належить комплекту цієї заявки.")
        if any(report.item.item_id == item_id for report in request.damage_reports):
            return OperationResult.failure("Повторний звіт пошкодження для одиниці заборонено.")
        report = DamageReport(request, item, description)
        inspection = ReturnInspection(item_id, InspectionResult.DAMAGED, report)
        try:
            request.equipment_set.add_return_inspection(inspection)
            request.add_return_inspection(inspection)
        except (ValueError, RuntimeError) as exc:
            return OperationResult.failure(str(exc))
        item.set_status(EquipmentItemStatus.DAMAGED)
        item.set_damage_report(report)
        request.add_damage_report(report)
        return OperationResult.success(
            f"Пошкодження зареєстровано для одиниці {item_id}. Опис: {description}."
        )

    def mark_item_inspected(self, request, item_id: str):
        if request is None or request.equipment_set is None:
            return OperationResult.failure("Заявку або комплект не знайдено.")
        if not request.state.can_report_damage():
            return OperationResult.failure("Перевірка неможлива в поточному стані.")
        item = next((value for value in request.equipment_set.items
                     if value.item_id == item_id), None)
        if item is None:
            return OperationResult.failure("Одиниця не належить комплекту цієї заявки.")
        inspection = ReturnInspection(item_id, InspectionResult.HEALTHY)
        try:
            request.equipment_set.add_return_inspection(inspection)
            request.add_return_inspection(inspection)
        except (ValueError, RuntimeError) as exc:
            return OperationResult.failure(str(exc))
        return OperationResult.success(f"Одиницю {item_id} перевірено.")
