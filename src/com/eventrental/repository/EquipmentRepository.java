package com.eventrental.repository;

import com.eventrental.model.Equipment;
import com.eventrental.model.EquipmentItem;
import java.util.List;
import java.util.Optional;

/** Контракт сховища каталогу обладнання. */
public interface EquipmentRepository {
    Optional<Equipment> findEquipmentById(String id);
    Optional<EquipmentItem> findItemById(String itemId);
    List<Equipment> findAllEquipment();
}
