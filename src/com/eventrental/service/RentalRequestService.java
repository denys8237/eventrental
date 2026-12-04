package com.eventrental.service;

import com.eventrental.model.*;
import com.eventrental.repository.*;
import java.util.Optional;
import java.util.UUID;

/** Сервіс створення та пошуку заявок. */
public class RentalRequestService {
    private final RentalRequestRepository requestRepository;
    private final EquipmentRepository equipmentRepository;

    public RentalRequestService(RentalRequestRepository requestRepository, EquipmentRepository equipmentRepository) {
        this.requestRepository = requestRepository;
        this.equipmentRepository = equipmentRepository;
    }

    public OperationResult createRequest(Event event) {
        try {
            RentalRequest request = new RentalRequest(event);
            if (requestRepository.findAll().size() >= 1000) return OperationResult.failure("Досягнуто навчальний ліміт заявок.");
            requestRepository.save(request);
            return OperationResult.success("Заявку створено. Номер: " + request.getId());
        } catch (RuntimeException e) { return OperationResult.failure(e.getMessage()); }
    }

    public Optional<RentalRequest> findById(UUID id) { return requestRepository.findById(id); }

    public OperationResult addPosition(RentalRequest request, String equipmentId, int quantity) {
        if (request == null) return OperationResult.failure("Заявку не знайдено.");
        if (request.getStatus() != RentalRequestStatus.NEW) return OperationResult.failure("Позиції можна змінювати лише для нової заявки.");
        Optional<Equipment> equipment = equipmentRepository.findEquipmentById(equipmentId);
        if (equipment.isEmpty()) return OperationResult.failure("Тип обладнання не знайдено.");
        boolean duplicatePosition = request.getPositions().stream()
                .anyMatch(position -> position.getEquipment().getId().equals(equipmentId));
        if (duplicatePosition) return OperationResult.failure("Цей тип обладнання вже додано до заявки.");
        try { request.addPosition(new RequestPosition(equipment.get(), quantity)); return OperationResult.success("Позицію додано."); }
        catch (RuntimeException e) { return OperationResult.failure(e.getMessage()); }
    }
}
