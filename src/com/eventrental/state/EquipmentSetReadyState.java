package com.eventrental.state;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestStatus;

/** Заявка має готовий комплект і очікує монтажу. */
public class EquipmentSetReadyState implements RentalRequestState {
    public boolean canFormEquipmentSet() { return false; }
    public boolean canStartInstallation() { return true; }
    public boolean canCompleteInstallation() { return false; }
    public boolean canStartDismantling() { return false; }
    public boolean canReportDamage() { return false; }
    public boolean canCompleteReturn() { return false; }

    public void formEquipmentSet(RentalRequest request) { throw new IllegalStateException("Комплект уже сформовано."); }
    public void startInstallation(RentalRequest request) {
        request.setStatus(RentalRequestStatus.INSTALLATION_IN_PROGRESS);
        request.setState(new InstallationState());
    }
    public void completeInstallation(RentalRequest request) { throw new IllegalStateException("Спочатку потрібно почати монтаж."); }
    public void startDismantling(RentalRequest request) { throw new IllegalStateException("Спочатку потрібно виконати монтаж."); }
    public void completeReturn(RentalRequest request) { throw new IllegalStateException("Повернення неможливе до демонтажу."); }
}
