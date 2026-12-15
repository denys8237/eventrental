package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import com.eventrental.tests.support.FakePositionStorageService;

import java.time.LocalDate;

/** Інтеграційна перевірка повного сценарію заявки до завершення повернення. */
public class EventRentalIntegrationTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment light = new Equipment("LIGHT", "Світло", "Освітлення");
        light.addItem(new EquipmentItem("LIGHT-001"));
        light.addItem(new EquipmentItem("LIGHT-002"));
        light.addItem(new EquipmentItem("LIGHT-003"));
        repository.addEquipment(light);

        RentalRequestService requests = new RentalRequestService(repository, repository,
                event -> new RentalRequest(event, new FakePositionStorageService()));
        Event event = new Event("Конференція", "Львів", LocalDate.now().plusDays(7));
        if (!requests.createRequest(event).isSuccess()) {
            throw new AssertionError("Заявку не створено.");
        }
        RentalRequest request = repository.findAll().get(0);
        if (!requests.addPosition(request, "LIGHT", 2).isSuccess()) {
            throw new AssertionError("Позицію заявки не додано.");
        }

        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        if (!setService.formSet(request).isSuccess()
                || request.getEquipmentSet().getItems().size() != 2) {
            throw new AssertionError("Комплект позицій не сформовано.");
        }

        InstallationService installation = new InstallationService();
        if (!installation.startInstallation(request).isSuccess()
                || !installation.completeInstallation(request).isSuccess()
                || !installation.startDismantling(request).isSuccess()) {
            throw new AssertionError("Операції монтажу й демонтажу не виконано.");
        }

        DamageService damage = new DamageService(repository);
        if (!damage.reportDamage(request, "LIGHT-002", "Подряпина корпусу").isSuccess()
                || !damage.markItemInspected(request, "LIGHT-001").isSuccess()
                || !setService.completeReturn(request).isSuccess()) {
            throw new AssertionError("Повернення й перевірку обладнання не завершено.");
        }
        if (request.getStatus() != RentalRequestStatus.COMPLETED
                || request.getDamageReports().size() != 1
                || repository.findItemById("LIGHT-002").orElseThrow().getStatus()
                        != EquipmentItemStatus.DAMAGED
                || repository.findItemById("LIGHT-003").orElseThrow().getStatus()
                        != EquipmentItemStatus.AVAILABLE) {
            throw new AssertionError("Стан заявки й одиниць після повернення некоректний.");
        }
        System.out.println("EventRentalIntegrationTest: успішно.");
    }
}
