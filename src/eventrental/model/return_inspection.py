from enum import Enum
from uuid import uuid4

class InspectionResult(str, Enum):
    HEALTHY = "HEALTHY"
    DAMAGED = "DAMAGED"


class ReturnInspection:
    Result = InspectionResult

    def __init__(self, equipment_item_id: str, result: InspectionResult, damage_report=None):
        if not isinstance(equipment_item_id, str) or not equipment_item_id.strip():
            raise ValueError("ID одиниці обов'язковий.")
        if result is None:
            raise ValueError("Результат перевірки обов'язковий.")
        if result == InspectionResult.DAMAGED and damage_report is None:
            raise ValueError("Пошкоджений результат потребує звіту.")
        if result == InspectionResult.HEALTHY and damage_report is not None:
            raise ValueError("Справна одиниця не має звіту.")
        self.id = uuid4()
        self.equipment_item_id = equipment_item_id
        self.result = result
        self.damage_report = damage_report
