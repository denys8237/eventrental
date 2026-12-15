package com.eventrental.service;

import com.eventrental.model.RentalRequest;
import java.util.Map;

/** Контракт перевірки доступності обладнання для заявки. */
public interface IEquipmentAvailability {
    Map<String, Integer> checkAvailability(RentalRequest request);
}
