package com.eventrental.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Звіт про пошкодження конкретної одиниці в межах заявки. */
public class DamageReport {
    private final UUID id = UUID.randomUUID();
    private final RentalRequest request;
    private final EquipmentItem item;
    private final String description;
    private final LocalDateTime reportedAt = LocalDateTime.now();

    public DamageReport(RentalRequest request, EquipmentItem item, String description) {
        if (request == null || item == null) throw new IllegalArgumentException("Заявка та одиниця обов'язкові.");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Опис пошкодження не може бути порожнім.");
        this.request = request;
        this.item = item;
        this.description = description;
    }

    public UUID getId() { return id; }
    public RentalRequest getRequest() { return request; }
    public EquipmentItem getItem() { return item; }
    public String getDescription() { return description; }
    public LocalDateTime getReportedAt() { return reportedAt; }
}
