package com.eventrental.service;

import com.eventrental.model.RentalRequest;
import java.util.Map;

/** Інтерфейс перевірки доступності обладнання. */
public interface AvailabilityService {
    Map<String, Integer> checkAvailability(RentalRequest request);
}
