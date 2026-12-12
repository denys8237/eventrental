package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.AvailabilityService;
import com.eventrental.service.InMemoryAvailabilityService;
import com.eventrental.tests.support.FakePositionStorageService;
import java.time.LocalDate;
import java.util.Map;

/** Перевірки доступності конкретних одиниць. */
public class AvailabilityServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        com.eventrental.demo.DemoData.initialize(repository);
        Equipment equipment = repository.findEquipmentById("LIGHT").orElseThrow();
        EquipmentItem one = repository.findItemById("LIGHT-001").orElseThrow();
        EquipmentItem two = repository.findItemById("LIGHT-002").orElseThrow();
        EquipmentItem three = repository.findItemById("LIGHT-003").orElseThrow();
        repository.addEquipment(equipment);

        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(2)), new FakePositionStorageService());
        request.addPosition(new RequestPosition(equipment, 1));
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        Map<String, Integer> result = availability.checkAvailability(request);
        if (result.get("LIGHT") != 3) throw new AssertionError("До резервування доступні всі три demo-одиниці.");
        one.setStatus(EquipmentItemStatus.RESERVED);
        two.setStatus(EquipmentItemStatus.RESERVED);
        result = availability.checkAvailability(request);
        if (result.get("LIGHT") != 1 || three.getStatus() != EquipmentItemStatus.AVAILABLE) {
            throw new AssertionError("Після комплектування доступною має лишатися лише LIGHT-003.");
        }

        Equipment speakers = new Equipment("SPEAK", "Акустика", "Звук");
        speakers.addItem(new EquipmentItem("SPEAK-001"));
        repository.addEquipment(speakers);
        RentalRequest firstSpeakerRequest = new RentalRequest(
                new Event("Захід 1", "Київ", LocalDate.now().plusDays(3)), new FakePositionStorageService());
        firstSpeakerRequest.addPosition(new RequestPosition(speakers, 1));
        repository.save(firstSpeakerRequest);
        RentalRequest secondSpeakerRequest = new RentalRequest(
                new Event("Захід 2", "Львів", LocalDate.now().plusDays(4)), new FakePositionStorageService());
        secondSpeakerRequest.addPosition(new RequestPosition(speakers, 1));
        repository.save(secondSpeakerRequest);
        if (availability.checkAvailability(firstSpeakerRequest).get("SPEAK") != 1
                || availability.checkAvailability(secondSpeakerRequest).get("SPEAK") != 1) {
            throw new AssertionError("Загальні правила мають підтримувати різні типи й кілька заявок.");
        }
        System.out.println("AvailabilityServiceTest: успішно.");
    }
}
