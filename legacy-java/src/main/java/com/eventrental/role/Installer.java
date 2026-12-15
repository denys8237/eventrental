package com.eventrental.role;

import com.eventrental.model.*;
import com.eventrental.service.*;

/** Роль Монтажника. */
public class Installer extends RentalParticipant implements IEquipmentAvailability {
    private final InstallationService installationService;
    private final AvailabilityService availabilityService;

    public Installer(String id, String name, InstallationService installationService,
                     AvailabilityService availabilityService) {
        super(id, name);
        this.installationService = installationService;
        this.availabilityService = availabilityService;
    }

    public OperationResult startInstallation(RentalRequest request) { return installationService.startInstallation(request); }
    public OperationResult completeInstallation(RentalRequest request) { return installationService.completeInstallation(request); }
    public OperationResult startDismantling(RentalRequest request) { return installationService.startDismantling(request); }
    public java.util.Map<String, Integer> checkAvailability(RentalRequest request) { return availabilityService.checkAvailability(request); }
    public String getRoleName() { return "Installer"; }
}
