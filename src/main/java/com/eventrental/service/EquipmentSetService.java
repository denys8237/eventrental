package com.eventrental.service;

import com.eventrental.model.*;
import com.eventrental.repository.*;
import com.eventrental.state.EquipmentSetReadyState;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Формує комплект, виконує монтажні переходи повернення. */
public class EquipmentSetService {
    private final EquipmentRepository equipmentRepository;
    private final RentalRequestRepository requestRepository;
    private final AvailabilityService availabilityService;

    public EquipmentSetService(EquipmentRepository equipmentRepository, RentalRequestRepository requestRepository,
                               AvailabilityService availabilityService) {
        this.equipmentRepository = equipmentRepository;
        this.requestRepository = requestRepository;
        this.availabilityService = availabilityService;
    }

    public OperationResult formSet(RentalRequest request) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        if (!request.getState().canFormEquipmentSet()) return OperationResult.failure("Комплект у поточному стані сформувати неможливо.");
        if (request.getPositions().isEmpty()) return OperationResult.failure("Заявка не містить позицій.");

        Set<String> equipmentIds = new HashSet<>();
        Set<String> itemIds = new HashSet<>();
        for (RequestPosition position : request.getPositions()) {
            Equipment equipment = position.getEquipment();
            if (!equipmentIds.add(equipment.getId())) {
                return OperationResult.failure("Заявка містить дубльовану позицію обладнання: " + equipment.getName());
            }
            for (EquipmentItem item : equipment.getItems()) {
                if (item.getStatus() == EquipmentItemStatus.AVAILABLE && !itemIds.add(item.getItemId())) {
                    return OperationResult.failure("Каталог містить дубльований ідентифікатор одиниці: " + item.getItemId());
                }
            }
        }

        Map<String, Integer> availability = availabilityService.checkAvailability(request);
        for (RequestPosition position : request.getPositions()) {
            int available = availability.getOrDefault(position.getEquipment().getId(), 0);
            if (available < position.getRequestedQuantity()) {
                return OperationResult.failure("Недостатньо доступного обладнання: " + position.getEquipment().getName());
            }
        }

        EquipmentSet equipmentSet = new EquipmentSet(request);
        java.util.Map<String, Integer> assignedCounts = new java.util.LinkedHashMap<>();
        for (RequestPosition position : request.getPositions()) {
            int count = 0;
            java.util.List<EquipmentItem> sortedItems = new java.util.ArrayList<>(position.getEquipment().getItems());
            sortedItems.sort(java.util.Comparator.comparing(EquipmentItem::getItemId));
            for (EquipmentItem item : sortedItems) {
                if (count >= position.getRequestedQuantity()) break;
                if (item.getStatus() != EquipmentItemStatus.AVAILABLE) continue;
                boolean reservedByOtherRequest = false;
                for (RentalRequest other : requestRepository.findAll()) {
                    if (other.getId().equals(request.getId()) || other.getEquipmentSet() == null) continue;
                    if (other.getEvent().getEventDate().equals(request.getEvent().getEventDate())
                            && other.getEquipmentSet().getItems().contains(item)) reservedByOtherRequest = true;
                }
                if (!reservedByOtherRequest) {
                    item.setStatus(EquipmentItemStatus.RESERVED);
                    item.setAssignedRequestId(request.getId());
                    equipmentSet.addItem(item);
                    count++;
                }
            }
            assignedCounts.put(position.getEquipment().getId(), count);
        }
        for (RequestPosition position : request.getPositions()) {
            int assigned = assignedCounts.getOrDefault(position.getEquipment().getId(), 0);
            if (assigned < position.getRequestedQuantity()) {
                for (EquipmentItem item : equipmentSet.getItems()) {
                    if (item.getStatus() == EquipmentItemStatus.RESERVED) item.setStatus(EquipmentItemStatus.AVAILABLE);
                    item.setAssignedRequestId(null);
                }
                return OperationResult.failure("Не вдалося призначити повну кількість: " + position.getEquipment().getName());
            }
        }

        request.setEquipmentSet(equipmentSet);
        request.setStatus(RentalRequestStatus.EQUIPMENT_SET_READY);
        request.setState(new EquipmentSetReadyState());
        requestRepository.save(request);
        return OperationResult.success("Комплект успішно сформовано.");
    }

    public OperationResult completeReturn(RentalRequest request) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        if (!request.getState().canCompleteReturn()) return OperationResult.failure("Повернення неможливе в поточному стані заявки.");
        if (request.getEquipmentSet() == null) return OperationResult.failure("У заявці немає комплекту.");
        if (!request.getEquipmentSet().isAllItemsInspected()
                || request.getEquipmentSet().getReturnInspections().size() != request.getEquipmentSet().getItems().size()) {
            return OperationResult.failure("Не всі одиниці комплекту перевірені.");
        }
        for (EquipmentItem item : request.getEquipmentSet().getItems()) {
            if (item.getStatus() != EquipmentItemStatus.DAMAGED) item.setStatus(EquipmentItemStatus.AVAILABLE);
            item.setAssignedRequestId(null);
        }
        request.getEquipmentSet().setInspectionCompleted(true);
        request.getState().completeReturn(request);
        requestRepository.save(request);
        return OperationResult.success("Повернення підтверджено. Заявка завершена.");
    }
}
