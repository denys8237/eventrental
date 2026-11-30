package com.eventrental.role;

import com.eventrental.model.*;
import com.eventrental.service.*;

/** Роль Організатора. */
public class Organizer extends RentalParticipant {
    private final RentalRequestService rentalRequestService;

    public Organizer(String id, String name, RentalRequestService rentalRequestService) {
        super(id, name);
        this.rentalRequestService = rentalRequestService;
    }

    public OperationResult createRequest(Event event) { return rentalRequestService.createRequest(event); }
    public OperationResult addPosition(RentalRequest request, String equipmentId, int quantity) { return rentalRequestService.addPosition(request, equipmentId, quantity); }
    public String getRoleName() { return "Organizer"; }
}
