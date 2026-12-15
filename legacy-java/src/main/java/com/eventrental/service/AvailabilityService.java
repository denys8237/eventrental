package com.eventrental.service;

import com.eventrental.model.RentalRequest;
import java.util.Map;

/** Інтерфейс перевірки доступності обладнання. */
public interface AvailabilityService extends IEquipmentAvailability {
    @Override
    Map<String, Integer> checkAvailability(RentalRequest request);
}
