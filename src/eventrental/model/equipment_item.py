from __future__ import annotations

from uuid import UUID

from eventrental.model.equipment_item_status import EquipmentItemStatus


class EquipmentItem:
    def __init__(self, item_id: str):
        if not isinstance(item_id, str) or not item_id.strip():
            raise ValueError("Ідентифікатор одиниці обов'язковий.")
        self.item_id = item_id
        self.status = EquipmentItemStatus.AVAILABLE
        self.equipment = None
        self.damage_report = None
        self.assigned_request_id: UUID | None = None

    def set_status(self, status: EquipmentItemStatus):
        self.status = status

    def set_equipment(self, equipment):
        self.equipment = equipment

    def set_damage_report(self, report):
        self.damage_report = report

    def set_assigned_request_id(self, request_id):
        self.assigned_request_id = request_id
