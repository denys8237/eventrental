package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import java.time.LocalDate;

/** Перевірки повного та неповного комплектування. */
public class EquipmentSetServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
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
