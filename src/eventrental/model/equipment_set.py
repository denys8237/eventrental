from __future__ import annotations

from uuid import UUID, uuid4


class EquipmentSet:
    """Комплект конкретних одиниць для заявки."""

    def __init__(self, request):
        if request is None:
            raise ValueError("Комплект потребує заявку.")
        self._id = uuid4()
        self._request = request
        self._items = []
        self.inspection_completed = False
        self._inspected_item_ids: set[str] = set()
        self._return_inspections: dict[str, object] = {}

    @property
    def id(self) -> UUID:
        return self._id

    @property
    def request(self):
        return self._request

    @property
    def items(self) -> tuple:
        return tuple(self._items)

    def add_item(self, item) -> None:
        if item is None:
            raise ValueError("Одиниця обладнання обов'язкова.")
        if any(value.item_id == item.item_id for value in self._items):
            raise RuntimeError("Дублювання одиниці в комплекті заборонено.")
        self._items.append(item)

    def mark_item_inspected(self, item) -> None:
        if item is None:
            raise ValueError("Одиниця обов'язкова.")
        if not any(value is item for value in self._items):
            raise ValueError("Одиниця не належить комплекту.")
        if item.item_id in self._inspected_item_ids:
            raise RuntimeError("Одиницю вже перевірено.")
        self._inspected_item_ids.add(item.item_id)

    def add_return_inspection(self, inspection) -> None:
        if inspection is None:
            raise ValueError("Результат перевірки обов'язковий.")
        if not any(item.item_id == inspection.equipment_item_id for item in self._items):
            raise ValueError("Результат перевірки стосується одиниці поза комплектом.")
        if inspection.equipment_item_id in self._return_inspections:
            raise RuntimeError("Повторна перевірка одиниці заборонена.")
        self._return_inspections[inspection.equipment_item_id] = inspection
        self.mark_item_inspected(next(
            item for item in self._items if item.item_id == inspection.equipment_item_id))

    @property
    def return_inspections(self) -> tuple:
        return tuple(self._return_inspections.values())

    def is_all_items_inspected(self) -> bool:
        if not self._items:
            return False
        return (len(self._inspected_item_ids) == len(self._items)
                and all(item.item_id in self._inspected_item_ids for item in self._items))
