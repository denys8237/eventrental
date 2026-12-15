package com.eventrental.service;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;

/** Створює заявку з її runtime-залежностями. */
public interface RentalRequestFactory {
    RentalRequest create(Event event);
}
