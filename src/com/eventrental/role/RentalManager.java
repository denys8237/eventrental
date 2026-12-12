package com.eventrental.role;

import com.eventrental.model.*;
import com.eventrental.service.*;

/** Роль Менеджера прокату. */
public class RentalManager extends RentalParticipant implements IEquipmentAvailability {
    private final AvailabilityService availabilityService;
    private final EquipmentSetService equipmentSetService;
    private final DamageService damageService;

    public RentalManager(String id, String name, AvailabilityService availabilityService,
                         EquipmentSetService equipmentSetService, DamageService damageService) {
        super(id, name);
        this.availabilityService = availabilityService;
        this.equipmentSetService = equipmentSetService;
        this.damageService = damageService;
    }

    public java.util.Map<String, Integer> checkAvailability(RentalRequest request) { return availabilityService.checkAvailability(request); }
    public OperationResult formEquipmentSet(RentalRequest request) { return equipmentSetService.formSet(request); }
    public OperationResult reportDamage(RentalRequest request, String itemId, String description) { return damageService.reportDamage(request, itemId, description); }
    public OperationResult completeReturn(RentalRequest request) { return equipmentSetService.completeReturn(request); }
    public OperationResult completeReturnWithInspection(RentalRequest request, String healthyItemId) {
        OperationResult inspected = damageService.markItemInspected(request, healthyItemId);
        if (!inspected.isSuccess()) return inspected;
        OperationResult returned = equipmentSetService.completeReturn(request);
        if (returned.isSuccess()) {
            return OperationResult.success(inspected.getMessage() + " Повернення завершено. Стан: "
                    + request.getStatus() + ".");
        }
        return returned;
    }
    public String getRoleName() { return "RentalManager"; }
}
