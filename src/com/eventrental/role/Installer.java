package com.eventrental.role;

import com.eventrental.model.*;
import com.eventrental.service.*;

/** Роль Монтажника. */
public class Installer extends RentalParticipant {
    private final InstallationService installationService;

    public Installer(String id, String name, InstallationService installationService) {
        super(id, name);
        this.installationService = installationService;
    }

    public OperationResult startInstallation(RentalRequest request) { return installationService.startInstallation(request); }
    public OperationResult completeInstallation(RentalRequest request) { return installationService.completeInstallation(request); }
    public OperationResult startDismantling(RentalRequest request) { return installationService.startDismantling(request); }
    public String getRoleName() { return "Installer"; }
}
