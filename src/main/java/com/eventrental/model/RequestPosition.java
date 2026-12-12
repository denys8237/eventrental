package com.eventrental.model;

/** Позиція заявки на конкретний тип обладнання. */
public class RequestPosition extends RequestItem {
    public RequestPosition(Equipment equipment, int requestedQuantity) {
        super(equipment, requestedQuantity);
    }
}
