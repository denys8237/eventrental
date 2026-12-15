package com.eventrental.role;

import com.eventrental.model.*;
import com.eventrental.service.*;

/** Роль Організатора. */
public class Organizer extends RentalParticipant implements IEquipmentAvailability {
    private final RentalRequestService rentalRequestService;
    private final AvailabilityService availabilityService;

    public Organizer(String id, String name, RentalRequestService rentalRequestService,
                     AvailabilityService availabilityService) {
        super(id, name);
        this.rentalRequestService = rentalRequestService;
        this.availabilityService = availabilityService;
    }

    public OperationResult createRequest(Event event) { return rentalRequestService.createRequest(event); }
    public OperationResult addPosition(RentalRequest request, String equipmentId, int quantity) { return rentalRequestService.addPosition(request, equipmentId, quantity); }
    public java.util.Map<String, Integer> checkAvailability(RentalRequest request) { return availabilityService.checkAvailability(request); }
    public String getRoleName() { return "Organizer"; }
}
