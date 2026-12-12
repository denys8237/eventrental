package com.eventrental.state;

import com.eventrental.model.RentalRequest;

/** Кінцевий стан заявки. */
public class CompletedState implements RentalRequestState {
    public boolean canFormEquipmentSet() { return false; }
    public boolean canStartInstallation() { return false; }
    public boolean canCompleteInstallation() { return false; }
    public boolean canStartDismantling() { return false; }
    public boolean canReportDamage() { return false; }
    public boolean canCompleteReturn() { return false; }

    public void formEquipmentSet(RentalRequest request) { throw new IllegalStateException("Заявка вже завершена."); }
    public void startInstallation(RentalRequest request) { throw new IllegalStateException("Заявка вже завершена."); }
    public void completeInstallation(RentalRequest request) { throw new IllegalStateException("Заявка вже завершена."); }
    public void startDismantling(RentalRequest request) { throw new IllegalStateException("Заявка вже завершена."); }
    public void completeReturn(RentalRequest request) { throw new IllegalStateException("Заявка вже завершена."); }
}
