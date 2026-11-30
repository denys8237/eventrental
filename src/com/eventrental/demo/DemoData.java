package com.eventrental.demo;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;

/** Створює початковий каталог для демонстрації без БД. */
public class DemoData {
    public static void initialize(InMemoryRentalRepository repository) {
        Equipment speakers = new Equipment("SPEAK", "Акустична система", "Звук");
        speakers.addItem(new EquipmentItem("SPEAK-1"));
        speakers.addItem(new EquipmentItem("SPEAK-2"));
        Equipment lights = new Equipment("LIGHT", "Світловий прожектор", "Світло");
        lights.addItem(new EquipmentItem("LIGHT-1"));
        lights.addItem(new EquipmentItem("LIGHT-2"));
        repository.addEquipment(speakers);
        repository.addEquipment(lights);
    }
}
