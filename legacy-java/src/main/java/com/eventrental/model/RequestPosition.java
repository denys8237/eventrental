package com.eventrental.model;

/** Позиція заявки на конкретний тип обладнання. */
public class RequestPosition extends RequestItem {
    private final Object requestEquipmentCode;
    private final Object requestEquipmentName;
    private final Object requestQuantity;
    private final Object requestAvailabilityStatus;
    private final boolean containsRequestCode;

    public RequestPosition(Equipment equipment, int requestedQuantity) {
        super(equipment, requestedQuantity);
        this.requestEquipmentCode = equipment.getId();
        this.requestEquipmentName = equipment.getName();
        this.requestQuantity = requestedQuantity;
        this.requestAvailabilityStatus = getAvailabilityStatus().name();
        this.containsRequestCode = true;
    }

    public RequestPosition(Equipment equipment) {
        this(equipment, 1);
    }

    private RequestPosition(Object equipmentCode, Object equipmentName, Object requestedQuantity,
                            Object availabilityStatus, boolean containsRequestCode) {
        super(new Equipment("REQUEST", "Необроблене значення", "Запит"), 1);
        this.requestEquipmentCode = equipmentCode;
        this.requestEquipmentName = equipmentName;
        this.requestQuantity = requestedQuantity;
        this.requestAvailabilityStatus = availabilityStatus;
        this.containsRequestCode = containsRequestCode;
    }

    public static RequestPosition fromRequestValues(Object equipmentCode, Object equipmentName,
                                                    Object requestedQuantity, Object availabilityStatus) {
        return new RequestPosition(equipmentCode, equipmentName, requestedQuantity,
                availabilityStatus, true);
    }

    public static RequestPosition fromRequestValues(Object equipmentCode, Object equipmentName,
                                                    Object requestedQuantity, Object availabilityStatus,
                                                    boolean containsRequestCode) {
        return new RequestPosition(equipmentCode, equipmentName, requestedQuantity,
                availabilityStatus, containsRequestCode);
    }

    public Object getRequestEquipmentCode() {
        return requestEquipmentCode;
    }

    public Object getRequestEquipmentName() {
        return requestEquipmentName;
    }

    public Object getRequestQuantity() {
        return requestQuantity;
    }

    public Object getRequestAvailabilityStatus() {
        return requestAvailabilityStatus;
    }

    public boolean containsRequestCode() {
        return containsRequestCode;
    }
}
