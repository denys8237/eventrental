package com.eventrental.service;

import com.eventrental.model.*;
import com.eventrental.repository.EquipmentRepository;

/** Реєструє пошкодження конкретної одиниці комплекта. */
public class DamageService {
    private final EquipmentRepository equipmentRepository;

    public DamageService(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    public OperationResult reportDamage(RentalRequest request, String itemId, String description) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        if (!request.getState().canReportDamage()) return OperationResult.failure("Пошкодження можна фіксувати лише після демонтажу.");
        if (description == null || description.isBlank()) return OperationResult.failure("Опис пошкодження не може бути порожнім.");
        if (request.getEquipmentSet() == null) return OperationResult.failure("У заявці немає комплекту.");

        EquipmentItem selected = null;
        for (EquipmentItem item : request.getEquipmentSet().getItems()) {
            if (item.getItemId().equals(itemId)) selected = item;
        }
        if (selected == null) return OperationResult.failure("Одиниця не належить комплекту цієї заявки.");

        try {
            DamageReport report = new DamageReport(request, selected, description);
            for (DamageReport existing : request.getDamageReports()) {
                if (existing.getItem().getItemId().equals(itemId)) return OperationResult.failure("Повторний звіт пошкодження для одиниці заборонено.");
            }
            selected.setStatus(EquipmentItemStatus.DAMAGED);
            selected.setDamageReport(report);
            request.addDamageReport(report);
            ReturnInspection inspection = new ReturnInspection(itemId, ReturnInspection.Result.DAMAGED, report);
            request.getEquipmentSet().addReturnInspection(inspection);
            request.addReturnInspection(inspection);
            return OperationResult.success("Пошкодження зареєстровано для одиниці " + itemId
                    + ". Опис: " + description + ".");
        } catch (RuntimeException e) { return OperationResult.failure(e.getMessage()); }
    }

    public OperationResult markItemInspected(RentalRequest request, String itemId) {
        if (request == null || request.getEquipmentSet() == null) return OperationResult.failure("Заявку або комплект не знайдено.");
        if (!request.getState().canReportDamage()) return OperationResult.failure("Перевірка неможлива в поточному стані.");
        for (EquipmentItem item : request.getEquipmentSet().getItems()) {
            if (item.getItemId().equals(itemId)) {
                try {
                    ReturnInspection inspection = new ReturnInspection(itemId, ReturnInspection.Result.HEALTHY, null);
                    request.getEquipmentSet().addReturnInspection(inspection);
                    request.addReturnInspection(inspection);
                } catch (RuntimeException e) {
                    return OperationResult.failure(e.getMessage());
                }
                return OperationResult.success("Одиницю " + itemId + " перевірено.");
            }
        }
        return OperationResult.failure("Одиниця не належить комплекту цієї заявки.");
    }
}
