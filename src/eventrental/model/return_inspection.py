from __future__ import annotations

from enum import StrEnum
from uuid import UUID, uuid4


class ReturnInspection:
    """Результат перевірки конкретної одиниці комплекту після повернення."""

    class Result(StrEnum):
        HEALTHY = "HEALTHY"
        DAMAGED = "DAMAGED"

    def __init__(self, equipment_item_id: str, result: ReturnInspection.Result, damage_report=None):
        if not isinstance(equipment_item_id, str) or not equipment_item_id.strip():
            raise ValueError("ID одиниці обов'язковий.")
        if result is None:
            raise ValueError("Результат перевірки обов'язковий.")
        if result == ReturnInspection.Result.DAMAGED and damage_report is None:
            raise ValueError("Пошкоджений результат потребує звіту.")
        if result == ReturnInspection.Result.HEALTHY and damage_report is not None:
            raise ValueError("Справна одиниця не має звіту.")
        self._id = uuid4()
        self._equipment_item_id = equipment_item_id
        self._result = result
        self._damage_report = damage_report

    @property
    def id(self) -> UUID:
        return self._id

    @property
    def equipment_item_id(self) -> str:
        return self._equipment_item_id

    @property
    def result(self) -> ReturnInspection.Result:
        return self._result

    @property
    def damage_report(self):
        return self._damage_report
