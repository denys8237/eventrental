from __future__ import annotations

from dataclasses import dataclass, field


@dataclass
class Equipment:
    equipment_id: str
    name: str
    category: str | None = None
    items: list = field(default_factory=list)

    def __post_init__(self):
        if not isinstance(self.equipment_id, str) or not self.equipment_id.strip():
            raise ValueError("Ідентифікатор обладнання обов'язковий.")
        if not isinstance(self.name, str) or not self.name.strip():
            raise ValueError("Назва обладнання обов'язкова.")

    @property
    def id(self):
        return self.equipment_id

    def get_items(self):
        return tuple(self.items)

    def add_item(self, item):
        item.set_equipment(self)
        self.items.append(item)
