package com.eventrental.state;

import com.eventrental.model.RentalRequest;

/** Контракт допустимих операцій у поточному стані заявки. */
public interface RentalRequestState {
    boolean canFormEquipmentSet();
    boolean canStartInstallation();
    boolean canCompleteInstallation();
    boolean canStartDismantling();
    boolean canReportDamage();
    boolean canCompleteReturn();
    void formEquipmentSet(RentalRequest request);
    void startInstallation(RentalRequest request);
    void completeInstallation(RentalRequest request);
    void startDismantling(RentalRequest request);
    void completeReturn(RentalRequest request);
}
