package com.eventrental.service;

import com.eventrental.model.RentalRequest;
import java.util.Map;

/** Інтерфейс перевірки доступності обладнання для заявки. */
public interface IDostupnistObladnannia {
    Map<String, Integer> checkAvailability(RentalRequest request);
}
