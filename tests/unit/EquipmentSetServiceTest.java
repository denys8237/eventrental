package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import java.time.LocalDate;

/** Перевірки повного та неповного комплектування. */
public class EquipmentSetServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        com.eventrental.demo.DemoData.initialize(repository);
        Equipment light = repository.findEquipmentById("LIGHT").orElseThrow();
        RentalRequest demoRequest = new RentalRequest(new Event("Демо", "Київ", java.time.LocalDate.now().plusDays(1)));
        demoRequest.addPosition(new RequestPosition(light, 2));
        repository.save(demoRequest);
        AvailabilityService demoAvailability = new InMemoryAvailabilityService(repository);
        EquipmentSetService demoSet = new EquipmentSetService(repository, repository, demoAvailability);
        if (!demoSet.formSet(demoRequest).isSuccess()) throw new AssertionError("Demo-комплект не сформовано.");
        if (demoRequest.getStatus() != RentalRequestStatus.EQUIPMENT_SET_READY) throw new AssertionError("Очікувано EQUIPMENT_SET_READY.");
        if (demoRequest.getEquipmentSet().getItems().size() != 2
                || !demoRequest.getEquipmentSet().getItems().stream().anyMatch(item -> item.getItemId().equals("LIGHT-001"))
                || !demoRequest.getEquipmentSet().getItems().stream().anyMatch(item -> item.getItemId().equals("LIGHT-002"))) {
            throw new AssertionError("Очікувано комплект LIGHT-001 і LIGHT-002.");
        }
        try {
            demoRequest.getEquipmentSet().addItem(repository.findItemById("LIGHT-001").orElseThrow());
            throw new AssertionError("Дублювання одиниці має бути відхилено.");
        } catch (IllegalStateException expected) {
        }

        Equipment equipment = new Equipment("SPEAK", "Акустика", "Звук");
        equipment.addItem(new EquipmentItem("SPEAK-1"));
        repository.addEquipment(equipment);
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(1)));
        request.addPosition(new RequestPosition(equipment, 2));
        repository.save(request);
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        if (setService.formSet(request).isSuccess()) throw new AssertionError("Неповний комплект мав бути відхилений.");
        if (request.getPositions().isEmpty()) throw new AssertionError("Позиції не повинні губитися.");
        System.out.println("EquipmentSetServiceTest: успішно.");
    }
}
