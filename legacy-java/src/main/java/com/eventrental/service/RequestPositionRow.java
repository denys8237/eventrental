package com.eventrental.service;

/** Нейтральне представлення п'яти атрибутів позиції заявки. */
public record RequestPositionRow(
        String rentalRequestId,
        String equipmentCode,
        String equipmentName,
        int requestedQuantity,
        String availabilityStatus) {
}
