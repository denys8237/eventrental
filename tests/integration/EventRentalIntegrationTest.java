package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;

import java.time.LocalDate;

/** Інтеграційна перевірка повного сценарію заявка — комплект — монтаж — повернення. */
public class EventRentalIntegrationTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("SPEAK", "Акустика", "Звук");
        equipment.addItem(new EquipmentItem("SPEAK-1"));
        repository.addEquipment(equipment);

        RentalRequestService requests = new RentalRequestService(repository, repository);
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
