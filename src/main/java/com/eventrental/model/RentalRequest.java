package com.eventrental.model;

import com.eventrental.state.*;
import com.eventrental.service.PositionStorageService;
import com.google.inject.Inject;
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
    private final List<RequestPosition> positions;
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
        if (positionStorageService == null) throw new IllegalArgumentException("Сервіс сховища обов'язковий.");
        this.event = event;
        this.positionStorageService = positionStorageService;
        this.positions = new ArrayList<>();
        this.status = RentalRequestStatus.NEW;
        this.state = new NewState();
    }

    public UUID getId() { return id; }
    public Event getEvent() { return event; }
    public String getOrganizerName() { return organizerName; }
    public void setOrganizerName(String organizerName) {
        if (organizerName == null || organizerName.isBlank()) throw new IllegalArgumentException("Назва організатора обов'язкова.");
        this.organizerName = organizerName;
    }
    public List<RequestPosition> getPositions() { return positions; }
    public List<DamageReport> getDamageReports() { return Collections.unmodifiableList(damageReports); }
    public List<ReturnInspection> getReturnInspections() { return Collections.unmodifiableList(returnInspections); }
    public EquipmentSet getEquipmentSet() { return equipmentSet; }
    public RentalRequestStatus getStatus() { return status; }
    public RentalRequestState getState() { return state; }

    public void addPosition(RequestPosition position) {
        if (status != RentalRequestStatus.NEW) throw new IllegalStateException("Позиції можна змінювати лише у стані NEW.");
        if (position == null) throw new IllegalArgumentException("Позиція заявки обов'язкова.");
        positionStorageService.savePosition(this, position);
        positions.add(position);
    }

    public void setEquipmentSet(EquipmentSet equipmentSet) { this.equipmentSet = equipmentSet; }
    public void setStatus(RentalRequestStatus status) { this.status = status; }
    public void setState(RentalRequestState state) { this.state = state; }
    public void addDamageReport(DamageReport damageReport) { damageReports.add(damageReport); }
    public void addReturnInspection(ReturnInspection inspection) {
        if (inspection == null) throw new IllegalArgumentException("Результат перевірки обов'язковий.");
        if (returnInspections.stream().anyMatch(value -> value.getEquipmentItemId().equals(inspection.getEquipmentItemId()))) {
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
