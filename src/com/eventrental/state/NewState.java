package com.eventrental.state;

import com.eventrental.model.RentalRequest;

/** Початковий стан заявки. */
public class NewState implements RentalRequestState {
    public boolean canFormEquipmentSet() { return true; }
    public boolean canStartInstallation() { return false; }
    public boolean canCompleteInstallation() { return false; }
    public boolean canStartDismantling() { return false; }
    public boolean canReportDamage() { return false; }
    public boolean canCompleteReturn() { return false; }

    public void formEquipmentSet(RentalRequest request) {
        throw new UnsupportedOperationException("Комплект потрібно сформувати через EquipmentSetService.");
    }
    public void startInstallation(RentalRequest request) { throw new IllegalStateException("Монтаж неможливий до формування комплекту."); }
    public void completeInstallation(RentalRequest request) { throw new IllegalStateException("Монтаж ще не розпочато."); }
    public void startDismantling(RentalRequest request) { throw new IllegalStateException("Демонтаж неможливий до монтажу."); }
    public void completeReturn(RentalRequest request) { throw new IllegalStateException("Повернення неможливе до демонтажу."); }
}
