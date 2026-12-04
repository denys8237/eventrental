package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.AvailabilityService;
import com.eventrental.service.InMemoryAvailabilityService;
import java.time.LocalDate;
import java.util.Map;

/** Перевірки доступності конкретних одиниць. */
public class AvailabilityServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("LIGHT", "Світло", "Світло");
        EquipmentItem available = new EquipmentItem("LIGHT-1");
        EquipmentItem damaged = new EquipmentItem("LIGHT-2");
        damaged.setStatus(EquipmentItemStatus.DAMAGED);
        equipment.addItem(available);
        equipment.addItem(damaged);
        repository.addEquipment(equipment);

        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(2)));
        request.addPosition(new RequestPosition(equipment, 1));
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        Map<String, Integer> result = availability.checkAvailability(request);
        if (result.get("LIGHT") != 1) throw new AssertionError("Пошкоджену одиницю або зарезервований стан не може бути враховано доступним.");
        available.setStatus(EquipmentItemStatus.RESERVED);
        result = availability.checkAvailability(request);
        if (result.get("LIGHT") != 0) throw new AssertionError("Зарезервована одиниця повинна бути недоступною.");
        System.out.println("AvailabilityServiceTest: успішно.");
    }
}
