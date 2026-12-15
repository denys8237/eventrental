from uuid import uuid4


class EquipmentSet:
    def __init__(self, request):
        if request is None:
            raise ValueError("Комплект потребує заявку.")
        self.id = uuid4()
        self.request = request
        self.items = []
        self.inspection_completed = False
        self._inspected_item_ids = set()
        self._return_inspections = {}

    def add_item(self, item):
        if item is None:
            raise ValueError("Одиниця обладнання обов'язкова.")
        if any(value.item_id == item.item_id for value in self.items):
            raise RuntimeError("Дублювання одиниці в комплекті заборонено.")
        self.items.append(item)

    def mark_item_inspected(self, item):
        if item is None:
            raise ValueError("Одиниця обов'язкова.")
        if item not in self.items:
            raise ValueError("Одиниця не належить комплекту.")
        if item.item_id in self._inspected_item_ids:
            raise RuntimeError("Одиницю вже перевірено.")
        self._inspected_item_ids.add(item.item_id)

    def add_return_inspection(self, inspection):
        if inspection is None:
            raise ValueError("Результат перевірки обов'язковий.")
        if not any(item.item_id == inspection.equipment_item_id for item in self.items):
            raise ValueError("Результат перевірки стосується одиниці поза комплектом.")
        if inspection.equipment_item_id in self._return_inspections:
            raise RuntimeError("Повторна перевірка одиниці заборонена.")
        self._return_inspections[inspection.equipment_item_id] = inspection
        item = next(item for item in self.items if item.item_id == inspection.equipment_item_id)
        self.mark_item_inspected(item)

    def get_return_inspections(self):
        return tuple(self._return_inspections.values())

    def is_all_items_inspected(self):
        return bool(self.items) and len(self._inspected_item_ids) == len(self.items)
