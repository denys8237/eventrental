package com.eventrental.state;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestStatus;

/** Стан очікування перевірки повернутого обладнання. */
public class AwaitingInspectionState implements RentalRequestState {
    public boolean canFormEquipmentSet() { return false; }
    public boolean canStartInstallation() { return false; }
    public boolean canCompleteInstallation() { return false; }
    public boolean canStartDismantling() { return false; }
    public boolean canReportDamage() { return true; }
    public boolean canCompleteReturn() { return true; }

    public void formEquipmentSet(RentalRequest request) { throw new IllegalStateException("Комплект уже сформовано."); }
    public void startInstallation(RentalRequest request) { throw new IllegalStateException("Монтаж уже завершено."); }
    public void completeInstallation(RentalRequest request) { throw new IllegalStateException("Монтаж уже завершено."); }
    public void startDismantling(RentalRequest request) { throw new IllegalStateException("Демонтаж уже виконано."); }
    public void completeReturn(RentalRequest request) {
        request.setStatus(RentalRequestStatus.COMPLETED);
        request.setState(new CompletedState());
    }
}
