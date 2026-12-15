package com.eventrental.service;

import com.eventrental.model.EquipmentItem;

/** Сервіс складського обліку обладнання. */
public interface WarehouseService {
    int getAvailableQuantity(String equipmentId);
    boolean reserve(EquipmentItem item);
    void release(EquipmentItem item);
}
