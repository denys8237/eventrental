from __future__ import annotations

from uuid import UUID

from eventrental.model.equipment_item_status import EquipmentItemStatus


class EquipmentItem:
    """Конкретна одиниця обладнання."""

    def __init__(self, item_id: str):
        if not isinstance(item_id, str) or not item_id.strip():
            raise ValueError("Ідентифікатор одиниці обов'язковий.")
        self._item_id = item_id
        self.status = EquipmentItemStatus.AVAILABLE
        self.equipment = None
        self.damage_report = None
        self.assigned_request_id: UUID | None = None

    @property
    def item_id(self) -> str:
        return self._item_id
