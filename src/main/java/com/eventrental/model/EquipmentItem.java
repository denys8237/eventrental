package com.eventrental.model;

import java.util.UUID;

/** Конкретна одиниця обладнання. */
public class EquipmentItem {
    private final String itemId;
    private EquipmentItemStatus status;
    private Equipment equipment;
    private DamageReport damageReport;
    private UUID assignedRequestId;

    public EquipmentItem(String itemId) {
        if (itemId == null || itemId.isBlank()) throw new IllegalArgumentException("Ідентифікатор одиниці обов'язковий.");
        this.itemId = itemId;
        this.status = EquipmentItemStatus.AVAILABLE;
    }

    public String getItemId() { return itemId; }
    public EquipmentItemStatus getStatus() { return status; }
    public Equipment getEquipment() { return equipment; }
    public DamageReport getDamageReport() { return damageReport; }
    public UUID getAssignedRequestId() { return assignedRequestId; }

    public void setStatus(EquipmentItemStatus status) { this.status = status; }
    public void setEquipment(Equipment equipment) { this.equipment = equipment; }
    public void setDamageReport(DamageReport damageReport) { this.damageReport = damageReport; }
    public void setAssignedRequestId(UUID assignedRequestId) { this.assignedRequestId = assignedRequestId; }
}
