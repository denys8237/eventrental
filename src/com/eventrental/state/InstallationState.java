package com.eventrental.state;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestStatus;

/** Стан монтажу та демонтажу обладнання. */
public class InstallationState implements RentalRequestState {
    private boolean installationCompleted;

    public boolean canFormEquipmentSet() { return false; }
    public boolean canStartInstallation() { return false; }
    public boolean canCompleteInstallation() { return !installationCompleted; }
    public boolean canStartDismantling() { return installationCompleted; }
    public boolean canReportDamage() { return false; }
    public boolean canCompleteReturn() { return false; }

    public void formEquipmentSet(RentalRequest request) { throw new IllegalStateException("Комплект уже сформовано."); }
    public void startInstallation(RentalRequest request) { throw new IllegalStateException("Монтаж уже розпочато."); }
    public void completeInstallation(RentalRequest request) { installationCompleted = true; }
    public void startDismantling(RentalRequest request) {
        if (!installationCompleted) throw new IllegalStateException("Спочатку потрібно завершити монтаж.");
        request.setStatus(RentalRequestStatus.AWAITING_INSPECTION);
        request.setState(new AwaitingInspectionState());
    }
    public void completeReturn(RentalRequest request) { throw new IllegalStateException("Спочатку потрібно провести демонтаж."); }
}
