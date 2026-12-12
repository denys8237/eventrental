package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import com.eventrental.tests.support.FakePositionStorageService;

import java.time.LocalDate;

/** Інтеграційна перевірка повного сценарію заявка — комплект — монтаж — повернення. */
public class EventRentalIntegrationTest {
    public static void run() {
        InMemoryRentalRepository demoRepository = new InMemoryRentalRepository();
        com.eventrental.demo.DemoData.initialize(demoRepository);
        AvailabilityService demoAvailability = new InMemoryAvailabilityService(demoRepository);
        RentalRequestService demoRequests = new RentalRequestService(demoRepository, demoRepository,
                event -> new RentalRequest(event, new FakePositionStorageService()));
        EquipmentSetService demoSet = new EquipmentSetService(demoRepository, demoRepository, demoAvailability);
        DamageService demoDamage = new DamageService(demoRepository);
        RentalRequest demoRequest = new RentalRequest(new Event("Демо", "Київ", LocalDate.now().plusDays(1)),
                new FakePositionStorageService());
        demoRequests.findById(demoRequest.getId());
        demoRepository.save(demoRequest);
        Equipment light = demoRepository.findEquipmentById("LIGHT").orElseThrow();
        demoRequest.addPosition(new RequestPosition(light, 2));
        if (!demoSet.formSet(demoRequest).isSuccess()) throw new AssertionError("Demo-комплект не сформовано.");
        InstallationService demoInstallation = new InstallationService();
        if (!demoInstallation.startInstallation(demoRequest).isSuccess()) throw new AssertionError("Demo-монтаж не розпочато.");
        if (!demoInstallation.completeInstallation(demoRequest).isSuccess()) throw new AssertionError("Demo-монтаж не завершено.");
        if (!demoInstallation.startDismantling(demoRequest).isSuccess()) throw new AssertionError("Demo-демонтаж не виконано.");
        if (!demoDamage.reportDamage(demoRequest, "LIGHT-002", "Подряпина корпусу").isSuccess()) throw new AssertionError("Пошкодження demo не зареєстровано.");
        if (!demoDamage.markItemInspected(demoRequest, "LIGHT-001").isSuccess()) throw new AssertionError("LIGHT-001 не перевірено.");
        if (!demoSet.completeReturn(demoRequest).isSuccess()) throw new AssertionError("Demo-повернення не завершено.");
        if (demoRequest.getStatus() != RentalRequestStatus.COMPLETED) throw new AssertionError("Ланцюжок demo не завершився у COMPLETED.");

        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("SPEAK", "Акустика", "Звук");
        equipment.addItem(new EquipmentItem("SPEAK-1"));
        repository.addEquipment(equipment);

        RentalRequestService requests = new RentalRequestService(repository, repository,
                event -> new RentalRequest(event, new FakePositionStorageService()));
        Event event = new Event("Конференція", "Львів", LocalDate.now().plusDays(7));
        OperationResult created = requests.createRequest(event);
        if (!created.isSuccess()) throw new AssertionError(created.getMessage());
        RentalRequest request = repository.findAll().get(0);
        if (!requests.addPosition(request, "SPEAK", 1).isSuccess()) throw new AssertionError("Позицію не додано.");

        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        if (!setService.formSet(request).isSuccess()) throw new AssertionError("Комплект не сформовано.");

        InstallationService installation = new InstallationService();
        if (!installation.startInstallation(request).isSuccess()) throw new AssertionError("Монтаж не розпочато.");
        if (!installation.completeInstallation(request).isSuccess()) throw new AssertionError("Монтаж не завершено.");
        if (!installation.startDismantling(request).isSuccess()) throw new AssertionError("Демонтаж не виконано.");

        DamageService damage = new DamageService(repository);
        if (!damage.markItemInspected(request, "SPEAK-1").isSuccess()) throw new AssertionError("Справну одиницю не перевірено.");
        if (!setService.completeReturn(request).isSuccess()) throw new AssertionError("Повернення не завершено.");
        if (request.getStatus() != RentalRequestStatus.COMPLETED) throw new AssertionError("Очікувано статус COMPLETED.");

        System.out.println("Інтеграційне тестування: успішно.");
    }
}
