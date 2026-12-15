package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import com.eventrental.tests.support.FakePositionStorageService;
import java.time.LocalDate;

/** Перевірки повного та неповного комплектування. */
public class EquipmentSetServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment light = new Equipment("LIGHT", "Світло", "Освітлення");
        light.addItem(new EquipmentItem("LIGHT-001"));
        light.addItem(new EquipmentItem("LIGHT-002"));
        light.addItem(new EquipmentItem("LIGHT-003"));
        repository.addEquipment(light);
        RentalRequest requestWithFullSet = new RentalRequest(
                new Event("Повний комплект", "Київ", LocalDate.now().plusDays(1)),
                new FakePositionStorageService());
        requestWithFullSet.addPosition(new RequestPosition(light, 2));
        repository.save(requestWithFullSet);
        AvailabilityService fullAvailability = new InMemoryAvailabilityService(repository);
        EquipmentSetService fullSetService =
                new EquipmentSetService(repository, repository, fullAvailability);
        if (!fullSetService.formSet(requestWithFullSet).isSuccess()) {
            throw new AssertionError("Комплектування не сформовано.");
        }
        if (requestWithFullSet.getStatus() != RentalRequestStatus.EQUIPMENT_SET_READY) {
            throw new AssertionError("Очікувано EQUIPMENT_SET_READY.");
        }
        if (requestWithFullSet.getEquipmentSet().getItems().size() != 2
                || !requestWithFullSet.getEquipmentSet().getItems().stream()
                        .anyMatch(item -> item.getItemId().equals("LIGHT-001"))
                || !requestWithFullSet.getEquipmentSet().getItems().stream()
                        .anyMatch(item -> item.getItemId().equals("LIGHT-002"))) {
            throw new AssertionError("Комплект має містити LIGHT-001 і LIGHT-002.");
        }
        try {
            requestWithFullSet.getEquipmentSet().addItem(repository.findItemById("LIGHT-001").orElseThrow());
            throw new AssertionError("Дублювання одиниці має бути відхилено.");
        } catch (IllegalStateException expected) {
        }

        Equipment equipment = new Equipment("SPEAK", "Акустика", "Звук");
        equipment.addItem(new EquipmentItem("SPEAK-1"));
        repository.addEquipment(equipment);
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(1)), new FakePositionStorageService());
        request.addPosition(new RequestPosition(equipment, 2));
        repository.save(request);
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        if (setService.formSet(request).isSuccess()) throw new AssertionError("Неповний комплект мав бути відхилений.");
        if (request.getPositions().isEmpty()) throw new AssertionError("Позиції не повинні губитися.");

        assertDuplicatePositionsRejected();
        assertDuplicateInventoryItemsRejected();
        System.out.println("EquipmentSetServiceTest: успішно.");
    }

    private static void assertDuplicatePositionsRejected() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("DUPLICATE", "Світлове обладнання", "Світло");
        EquipmentItem first = new EquipmentItem("DUPLICATE-001");
        EquipmentItem second = new EquipmentItem("DUPLICATE-002");
        equipment.addItem(first);
        equipment.addItem(second);
        repository.addEquipment(equipment);

        RentalRequest request = new RentalRequest(new Event("Дубльована заявка", "Київ", LocalDate.now().plusDays(1)), new FakePositionStorageService());
        request.addPosition(new RequestPosition(equipment, 1));
        request.addPosition(new RequestPosition(equipment, 1));
        repository.save(request);

        OperationResult result = new EquipmentSetService(repository, repository,
                new InMemoryAvailabilityService(repository)).formSet(request);
        if (result.isSuccess() || !result.getMessage().contains("дубльован")) {
            throw new AssertionError("Дубльовані позиції мають повертати зрозумілу відмову.");
        }
        assertUnchangedAfterRejectedSet(request, first, second);
    }

    private static void assertDuplicateInventoryItemsRejected() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("DUPLICATE-ITEM", "Світлове обладнання", "Світло");
        EquipmentItem first = new EquipmentItem("SHARED-001");
        EquipmentItem duplicateId = new EquipmentItem("SHARED-001");
        equipment.addItem(first);
        equipment.addItem(duplicateId);
        repository.addEquipment(equipment);

        RentalRequest request = new RentalRequest(new Event("Дубльована одиниця", "Київ", LocalDate.now().plusDays(1)), new FakePositionStorageService());
        request.addPosition(new RequestPosition(equipment, 2));
        repository.save(request);

        OperationResult result = new EquipmentSetService(repository, repository,
                new InMemoryAvailabilityService(repository)).formSet(request);
        if (result.isSuccess() || !result.getMessage().contains("дубльован")) {
            throw new AssertionError("Дубльований ідентифікатор одиниці має повертати відмову.");
        }
        assertUnchangedAfterRejectedSet(request, first, duplicateId);
    }

    private static void assertUnchangedAfterRejectedSet(RentalRequest request, EquipmentItem... items) {
        if (request.getStatus() != RentalRequestStatus.NEW || request.getEquipmentSet() != null) {
            throw new AssertionError("Після відмови заявка має залишатися NEW без комплекту.");
        }
        for (EquipmentItem item : items) {
            if (item.getStatus() != EquipmentItemStatus.AVAILABLE || item.getAssignedRequestId() != null) {
                throw new AssertionError("Після відмови не повинно залишатися зарезервованих одиниць.");
            }
        }
    }
}
