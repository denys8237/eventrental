package com.eventrental.model;

import com.eventrental.service.PositionStorageException;
import com.eventrental.service.PositionStorageService;
import com.eventrental.service.RequestPositionRow;
import com.eventrental.state.*;
import com.google.inject.Inject;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Заявка на прокат обладнання. */
public class RentalRequest {
    private final UUID id = UUID.randomUUID();
    private final Event event;
    private String organizerName = "Організатор демо";
    private final List<RequestPosition> positions = new ArrayList<>();
    private final List<DamageReport> damageReports = new ArrayList<>();
    private final List<ReturnInspection> returnInspections = new ArrayList<>();
    private EquipmentSet equipmentSet;
    private RentalRequestStatus status;
    private RentalRequestState state;
    private final PositionStorageService positionStorageService;

    @Inject
    public RentalRequest(Event event, PositionStorageService positionStorageService) {
        if (event == null) throw new IllegalArgumentException("Захід обов'язковий.");
        if (!event.getEventDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Дата заходу має бути пізніше за сьогоднішню дату.");
        }
        if (positionStorageService == null) {
            throw new IllegalArgumentException("Сервіс сховища обов'язковий.");
        }
        this.event = event;
        this.positionStorageService = positionStorageService;
        this.status = RentalRequestStatus.NEW;
        this.state = new NewState();
    }

    public UUID getId() { return id; }
    public Event getEvent() { return event; }
    public String getOrganizerName() { return organizerName; }

    public void setOrganizerName(String organizerName) {
        if (organizerName == null || organizerName.isBlank()) {
            throw new IllegalArgumentException("Назва організатора обов'язкова.");
        }
        this.organizerName = organizerName;
    }

    public synchronized List<RequestPosition> getPositions() {
        return Collections.unmodifiableList(new ArrayList<>(positions));
    }

    public List<DamageReport> getDamageReports() {
        return Collections.unmodifiableList(damageReports);
    }

    public List<ReturnInspection> getReturnInspections() {
        return Collections.unmodifiableList(returnInspections);
    }

    public EquipmentSet getEquipmentSet() { return equipmentSet; }
    public RentalRequestStatus getStatus() { return status; }
    public RentalRequestState getState() { return state; }

    public synchronized void addPosition(RequestPosition position) {
        if (status != RentalRequestStatus.NEW) {
            throw new IllegalStateException("Позиції можна змінювати лише у стані NEW.");
        }
        if (position == null) throw new IllegalArgumentException("Позиція заявки обов'язкова.");
        positionStorageService.savePosition(this, position);
        positions.add(position);
    }

    public synchronized RentalRequestResult readPositions() {
        try {
            List<RequestPosition> loaded = new ArrayList<>();
            for (RequestPositionRow row : positionStorageService.readPositions()) {
                RequestPosition position = new RequestPosition(
                        new Equipment(row.equipmentCode(), row.equipmentName(), "Веб-позиція"),
                        row.requestedQuantity());
                position.setAvailabilityStatus(AvailabilityStatus.valueOf(row.availabilityStatus()));
                loaded.add(position);
            }
            positions.clear();
            positions.addAll(loaded);
            return RentalRequestResult.readSuccess(loaded);
        } catch (PositionStorageException exception) {
            return RentalRequestResult.STORAGE_FAILURE;
        }
    }

    public synchronized RentalRequestResult addRequestPosition(RequestPosition requestPosition) {
        if (status != RentalRequestStatus.NEW) return RentalRequestResult.STATE_CHANGE_FORBIDDEN;

        String code = requiredText(requestPosition == null ? null : requestPosition.getRequestEquipmentCode());
        if (code == null) return validationFailure("Поле equipmentCode є обов'язковим і має містити текст.");
        String name = requiredText(requestPosition.getRequestEquipmentName());
        if (name == null) return validationFailure("Поле equipmentName є обов'язковим і має містити текст.");
        Integer quantity = validQuantity(requestPosition.getRequestQuantity());
        if (quantity == null) return validationFailure("Поле requestedQuantity має бути цілим числом від 1 до 100.");
        AvailabilityStatus availability = validAvailability(requestPosition.getRequestAvailabilityStatus());
        if (availability == null) {
            return validationFailure("Поле availabilityStatus має дорівнювати AVAILABLE, "
                    + "PARTIALLY_AVAILABLE або UNAVAILABLE.");
        }

        try {
            boolean duplicate = positionStorageService.readPositions().stream()
                    .anyMatch(row -> code.equals(row.equipmentCode()));
            if (duplicate) {
                return validationFailure("Код обладнання " + code + " уже використано в заявці.");
            }
            RequestPosition position = validPosition(code, name, quantity, availability);
            positionStorageService.savePosition(this, position);
            positions.add(position);
            return RentalRequestResult.POSITION_ADDED;
        } catch (PositionStorageException exception) {
            return RentalRequestResult.STORAGE_FAILURE;
        }
    }

    public synchronized RentalRequestResult updateRequestPosition(
            String pathEquipmentCode, RequestPosition requestPosition) {
        if (status != RentalRequestStatus.NEW) return RentalRequestResult.STATE_CHANGE_FORBIDDEN;
        try {
            if (!positionExists(pathEquipmentCode)) {
                return RentalRequestResult.positionNotFound(pathEquipmentCode);
            }
        } catch (PositionStorageException exception) {
            return RentalRequestResult.STORAGE_FAILURE;
        }

        Object requestedCode = requestPosition == null ? null : requestPosition.getRequestEquipmentCode();
        String code = requiredText(requestedCode);
        if (code == null) return validationFailure("Поле equipmentCode є обов'язковим і має містити текст.");
        String name = requiredText(requestPosition.getRequestEquipmentName());
        if (name == null) return validationFailure("Поле equipmentName є обов'язковим і має містити текст.");
        Integer quantity = validQuantity(requestPosition.getRequestQuantity());
        if (quantity == null) return validationFailure("Поле requestedQuantity має бути цілим числом від 1 до 100.");
        AvailabilityStatus availability = validAvailability(requestPosition.getRequestAvailabilityStatus());
        if (availability == null) {
            return validationFailure("Поле availabilityStatus має дорівнювати AVAILABLE, "
                    + "PARTIALLY_AVAILABLE або UNAVAILABLE.");
        }
        if (requestPosition.containsRequestCode() && !pathEquipmentCode.equals(code)) {
            return validationFailure("Код обладнання " + code + " у тілі має відповідати коду "
                    + pathEquipmentCode + " у шляху.");
        }

        try {
            RequestPosition position = validPosition(pathEquipmentCode, name, quantity, availability);
            positionStorageService.updatePosition(pathEquipmentCode, position);
            positions.removeIf(existing ->
                    pathEquipmentCode.equals(existing.getEquipment().getId()));
            positions.add(position);
            return RentalRequestResult.POSITION_UPDATED;
        } catch (PositionStorageException exception) {
            return RentalRequestResult.STORAGE_FAILURE;
        }
    }

    public synchronized RentalRequestResult removeRequestPosition(String equipmentCode) {
        if (status != RentalRequestStatus.NEW) return RentalRequestResult.STATE_CHANGE_FORBIDDEN;
        try {
            if (!positionExists(equipmentCode)) {
                return RentalRequestResult.positionNotFound(equipmentCode);
            }
            positionStorageService.deletePosition(equipmentCode);
            positions.removeIf(existing -> equipmentCode.equals(existing.getEquipment().getId()));
            return RentalRequestResult.POSITION_DELETED;
        } catch (PositionStorageException exception) {
            return RentalRequestResult.STORAGE_FAILURE;
        }
    }

    private boolean positionExists(String equipmentCode) {
        if (equipmentCode == null) return false;
        return positionStorageService.readPositions().stream()
                .anyMatch(row -> equipmentCode.equals(row.equipmentCode()));
    }

    private String requiredText(Object value) {
        if (!(value instanceof String text) || text.isBlank()) return null;
        return text;
    }

    private Integer validQuantity(Object value) {
        if (!(value instanceof Byte || value instanceof Short || value instanceof Integer
                || value instanceof Long || value instanceof BigInteger)) {
            return null;
        }
        BigInteger number = value instanceof BigInteger bigInteger
                ? bigInteger : BigInteger.valueOf(((Number) value).longValue());
        if (number.compareTo(BigInteger.ONE) < 0 || number.compareTo(BigInteger.valueOf(100)) > 0) {
            return null;
        }
        return number.intValue();
    }

    private AvailabilityStatus validAvailability(Object value) {
        if (!(value instanceof String text)) return null;
        try {
            return AvailabilityStatus.valueOf(text);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private RequestPosition validPosition(String code, String name, int quantity,
                                          AvailabilityStatus availability) {
        RequestPosition position = new RequestPosition(
                new Equipment(code, name, "Веб-позиція"), quantity);
        position.setAvailabilityStatus(availability);
        return position;
    }

    private RentalRequestResult validationFailure(String reason) {
        return RentalRequestResult.validationFailure(reason);
    }

    public void setEquipmentSet(EquipmentSet equipmentSet) { this.equipmentSet = equipmentSet; }
    public void setStatus(RentalRequestStatus status) { this.status = status; }
    public void setState(RentalRequestState state) { this.state = state; }
    public void addDamageReport(DamageReport damageReport) { damageReports.add(damageReport); }

    public void addReturnInspection(ReturnInspection inspection) {
        if (inspection == null) throw new IllegalArgumentException("Результат перевірки обов'язковий.");
        if (returnInspections.stream().anyMatch(value ->
                value.getEquipmentItemId().equals(inspection.getEquipmentItemId()))) {
            throw new IllegalStateException("Повторна перевірка одиниці заборонена.");
        }
        returnInspections.add(inspection);
    }

    public void reserveItems(com.eventrental.service.WarehouseService warehouseService) {
        if (warehouseService == null) throw new IllegalArgumentException("Сервіс складу обов'язковий.");
        if (equipmentSet == null) throw new IllegalStateException("Комплект заявки ще не сформований.");
        for (EquipmentItem item : equipmentSet.getItems()) {
            warehouseService.reserve(item);
        }
    }
}
