package com.eventrental.model;

import java.util.UUID;

/** Результат перевірки конкретної одиниці комплекту після повернення. */
public class ReturnInspection {
    public enum Result {
        HEALTHY,
        DAMAGED
    }

    private final UUID id = UUID.randomUUID();
    private final String equipmentItemId;
    private final Result result;
    private final DamageReport damageReport;

    public ReturnInspection(String equipmentItemId, Result result, DamageReport damageReport) {
        if (equipmentItemId == null || equipmentItemId.isBlank()) throw new IllegalArgumentException("ID одиниці обов'язковий.");
        if (result == null) throw new IllegalArgumentException("Результат перевірки обов'язковий.");
        if (result == Result.DAMAGED && damageReport == null) throw new IllegalArgumentException("Пошкоджений результат потребує звіту.");
        if (result == Result.HEALTHY && damageReport != null) throw new IllegalArgumentException("Справна одиниця не має звіту.");
        this.equipmentItemId = equipmentItemId;
        this.result = result;
        this.damageReport = damageReport;
    }

    public UUID getId() { return id; }
    public String getEquipmentItemId() { return equipmentItemId; }
    public Result getResult() { return result; }
    public DamageReport getDamageReport() { return damageReport; }
}
