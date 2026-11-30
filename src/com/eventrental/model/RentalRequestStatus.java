package com.eventrental.model;

/** Переліки можливих станів заявки. */
public enum RentalRequestStatus {
    NEW,
    EQUIPMENT_SET_READY,
    INSTALLATION_IN_PROGRESS,
    AWAITING_INSPECTION,
    COMPLETED
}
