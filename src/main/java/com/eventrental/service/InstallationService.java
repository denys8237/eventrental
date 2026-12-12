package com.eventrental.service;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.EquipmentItem;
import com.eventrental.model.EquipmentItemStatus;

/** Сервіс монтажу, завершення монтажу та демонтажу. */
public class InstallationService {
    public OperationResult startInstallation(RentalRequest request) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        try {
            if (!request.getState().canStartInstallation()) {
                return OperationResult.failure("Початок монтажу відхилено. Причина: монтаж неможливий "
                        + "у поточному стані заявки. Поточний стан: " + request.getStatus() + ".");
            }
            request.getState().startInstallation(request);
            if (request.getEquipmentSet() != null) {
                for (EquipmentItem item : request.getEquipmentSet().getItems()) item.setStatus(EquipmentItemStatus.IN_USE);
            }
            return OperationResult.success("Монтаж розпочато.");
        } catch (RuntimeException e) { return OperationResult.failure(e.getMessage()); }
    }

    public OperationResult completeInstallation(RentalRequest request) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        try {
            if (!request.getState().canCompleteInstallation()) return OperationResult.failure("Завершити монтаж неможливо.");
            request.getState().completeInstallation(request);
            return OperationResult.success("Монтаж завершено.");
        } catch (RuntimeException e) { return OperationResult.failure(e.getMessage()); }
    }

    public OperationResult startDismantling(RentalRequest request) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        try {
            if (!request.getState().canStartDismantling()) return OperationResult.failure("Демонтаж неможливий до завершення монтажу.");
            request.getState().startDismantling(request);
            return OperationResult.success("Демонтаж виконано. Очікується перевірка повернення.");
        } catch (RuntimeException e) { return OperationResult.failure(e.getMessage()); }
    }
}
