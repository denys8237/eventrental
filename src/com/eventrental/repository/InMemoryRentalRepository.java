package com.eventrental.repository;

import com.eventrental.model.*;
import java.util.*;

/** Навчальна реалізація репозиторіїв із зберіганням даних у пам'яті. */
public class InMemoryRentalRepository implements RentalRequestRepository, EquipmentRepository {
    private final Map<UUID, RentalRequest> requests = new HashMap<>();
    private final Map<String, Equipment> equipmentById = new HashMap<>();

    public void addEquipment(Equipment equipment) { equipmentById.put(equipment.getId(), equipment); }

    public RentalRequest save(RentalRequest request) { requests.put(request.getId(), request); return request; }
    public Optional<RentalRequest> findById(UUID id) { return Optional.ofNullable(requests.get(id)); }
    public List<RentalRequest> findAll() { return new ArrayList<>(requests.values()); }
    public Optional<Equipment> findEquipmentById(String id) { return Optional.ofNullable(equipmentById.get(id)); }
    public Optional<EquipmentItem> findItemById(String itemId) {
        for (Equipment equipment : equipmentById.values()) {
            for (EquipmentItem item : equipment.getItems()) if (item.getItemId().equals(itemId)) return Optional.of(item);
        }
        return Optional.empty();
    }
    public List<Equipment> findAllEquipment() { return new ArrayList<>(equipmentById.values()); }
}
