package com.eventrental.tests;

import com.eventrental.demo.DemoData;
import com.eventrental.model.Equipment;
import com.eventrental.repository.InMemoryRentalRepository;

/** Перевірка демо-каталогу без сторонніх бібліотек. */
public class DemoDataTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        if (repository.findAllEquipment().size() != 1) throw new AssertionError("Демо має містити лише тип LIGHT.");
        Equipment equipment = repository.findEquipmentById("LIGHT").orElseThrow();
        if (equipment.getItems().size() != 3) throw new AssertionError("Демо має містити рівно три одиниці.");
        if (equipment.getItems().stream().map(item -> item.getItemId()).noneMatch("LIGHT-001"::equals)
                || equipment.getItems().stream().map(item -> item.getItemId()).noneMatch("LIGHT-002"::equals)
                || equipment.getItems().stream().map(item -> item.getItemId()).noneMatch("LIGHT-003"::equals)) {
            throw new AssertionError("Очікувані ID: LIGHT-001, LIGHT-002, LIGHT-003.");
        }
        System.out.println("DemoDataTest: успішно.");
    }
}
