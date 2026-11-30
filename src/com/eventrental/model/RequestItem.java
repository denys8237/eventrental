package com.eventrental.model;

/** Позиція заявки на конкретний тип обладнання. */
public class RequestItem {
    private final Equipment equipment;
    private final int requestedQuantity;
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.UNAVAILABLE;

    public RequestItem(Equipment equipment, int requestedQuantity) {
        if (equipment == null) throw new IllegalArgumentException("Обладнання не вибране.");
        if (requestedQuantity < 1) throw new IllegalArgumentException("Кількість має бути не менше одного.");
        this.equipment = equipment;
        this.requestedQuantity = requestedQuantity;
    }

    /** Перевантажений конструктор: кількість за замовчуванням дорівнює одному. */
    public RequestItem(Equipment equipment) {
        this(equipment, 1);
    }

    public Equipment getEquipment() { return equipment; }
    public int getRequestedQuantity() { return requestedQuantity; }
    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }
}
