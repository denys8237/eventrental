package com.eventrental.demo;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;

/** Створює початковий каталог для демонстрації без БД. */
public class DemoData {
    public static void initialize(InMemoryRentalRepository repository) {
        Equipment lights = new Equipment("LIGHT", "Світловий прожектор", "Світло");
        lights.addItem(new EquipmentItem("LIGHT-001"));
        lights.addItem(new EquipmentItem("LIGHT-002"));
        lights.addItem(new EquipmentItem("LIGHT-003"));
        repository.addEquipment(lights);
    }
}
