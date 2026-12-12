package com.eventrental.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Комплект конкретних одиниць для заявки. */
public class EquipmentSet {
    private final UUID id = UUID.randomUUID();
    private final RentalRequest request;
    private final List<EquipmentItem> items = new ArrayList<>();
    private boolean inspectionCompleted;
    private final Set<String> inspectedItemIds = new java.util.HashSet<>();
    private final java.util.Map<String, ReturnInspection> returnInspections = new java.util.LinkedHashMap<>();

    public EquipmentSet(RentalRequest request) {
        if (request == null) throw new IllegalArgumentException("Комплект потребує заявку.");
        this.request = request;
    }

    public UUID getId() { return id; }
    public RentalRequest getRequest() { return request; }
    public List<EquipmentItem> getItems() { return Collections.unmodifiableList(items); }
    public boolean isInspectionCompleted() { return inspectionCompleted; }
    public void setInspectionCompleted(boolean inspectionCompleted) { this.inspectionCompleted = inspectionCompleted; }

    public void addItem(EquipmentItem item) {
        if (item == null) throw new IllegalArgumentException("Одиниця обладнання обов'язкова.");
        if (items.stream().anyMatch(value -> value.getItemId().equals(item.getItemId()))) {
            throw new IllegalStateException("Дублювання одиниці в комплекті заборонено.");
        }
        items.add(item);
    }

    public void markItemInspected(EquipmentItem item) {
        if (item == null) throw new IllegalArgumentException("Одиниця обов'язкова.");
        if (!items.contains(item)) throw new IllegalArgumentException("Одиниця не належить комплекту.");
        if (inspectedItemIds.contains(item.getItemId())) throw new IllegalStateException("Одиницю вже перевірено.");
        inspectedItemIds.add(item.getItemId());
    }

    public void addReturnInspection(ReturnInspection inspection) {
        if (inspection == null) throw new IllegalArgumentException("Результат перевірки обов'язковий.");
        if (!items.stream().anyMatch(item -> item.getItemId().equals(inspection.getEquipmentItemId()))) {
            throw new IllegalArgumentException("Результат перевірки стосується одиниці поза комплектом.");
        }
        if (returnInspections.containsKey(inspection.getEquipmentItemId())) {
            throw new IllegalStateException("Повторна перевірка одиниці заборонена.");
        }
        returnInspections.put(inspection.getEquipmentItemId(), inspection);
        markItemInspected(items.stream().filter(item -> item.getItemId().equals(inspection.getEquipmentItemId())).findFirst().orElseThrow());
    }

    public java.util.List<ReturnInspection> getReturnInspections() {
        return java.util.List.copyOf(returnInspections.values());
    }

    public boolean isAllItemsInspected() {
        if (items.isEmpty()) return false;
        return inspectedItemIds.size() == items.size() && items.stream().allMatch(item -> inspectedItemIds.contains(item.getItemId()));
    }
}
