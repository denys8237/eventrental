package com.eventrental.controller;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.RequestPosition;
import com.eventrental.view.EventRentalWebResponse;
import com.eventrental.view.EventRentalWebView;

/** Передає розпізнані значення запиту моделі й результат моделі вигляду. */
public class EventRentalController {
    private final RentalRequest rentalRequest;
    private final EventRentalWebView view;

    public EventRentalController(RentalRequest rentalRequest, EventRentalWebView view) {
        this.rentalRequest = rentalRequest;
        this.view = view;
    }

    public EventRentalWebResponse read() {
        return view.read(rentalRequest.readPositions());
    }

    public EventRentalWebResponse create(Object equipmentCode, Object equipmentName,
                                         Object requestedQuantity, Object availabilityStatus) {
        RequestPosition position = RequestPosition.fromRequestValues(
                equipmentCode, equipmentName, requestedQuantity, availabilityStatus);
        return view.mutation(rentalRequest.addRequestPosition(position));
    }

    public EventRentalWebResponse update(String pathCode, Object bodyCode, boolean bodyCodePresent,
                                         Object equipmentName, Object requestedQuantity,
                                         Object availabilityStatus) {
        Object code = bodyCodePresent ? bodyCode : pathCode;
        RequestPosition position = RequestPosition.fromRequestValues(
                code, equipmentName, requestedQuantity, availabilityStatus, bodyCodePresent);
        return view.mutation(rentalRequest.updateRequestPosition(pathCode, position));
    }

    public EventRentalWebResponse delete(String equipmentCode) {
        return view.mutation(rentalRequest.removeRequestPosition(equipmentCode));
    }

    public EventRentalWebResponse malformedRequest() {
        return view.malformedRequest();
    }

    public EventRentalWebResponse internalServerError() {
        return view.internalServerError();
    }
}
