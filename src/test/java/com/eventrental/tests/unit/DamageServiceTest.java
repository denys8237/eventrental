package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import com.eventrental.tests.support.FakePositionStorageService;
import java.time.LocalDate;

/** Перевірки реєстрації пошкодження. */
public class DamageServiceTest {
    public static void run() {
        InMemoryRentalRepository demoRepository = new InMemoryRentalRepository();
        com.eventrental.demo.DemoData.initialize(demoRepository);
        Equipment light = demoRepository.findEquipmentById("LIGHT").orElseThrow();
        RentalRequest demoRequest = new RentalRequest(new Event("Демо", "Київ", java.time.LocalDate.now().plusDays(1)), new FakePositionStorageService());
        demoRequest.addPosition(new RequestPosition(light, 2));
        demoRepository.save(demoRequest);
        AvailabilityService demoAvailability = new InMemoryAvailabilityService(demoRepository);
        EquipmentSetService demoSet = new EquipmentSetService(demoRepository, demoRepository, demoAvailability);
        if (!demoSet.formSet(demoRequest).isSuccess()) throw new AssertionError("Demo-комплект не сформовано.");
        InstallationService demoInstallation = new InstallationService();
        if (!demoInstallation.startInstallation(demoRequest).isSuccess()) throw new AssertionError("Монтаж demo не розпочато.");
        if (!demoInstallation.completeInstallation(demoRequest).isSuccess()) throw new AssertionError("Монтаж demo не завершено.");
        if (!demoInstallation.startDismantling(demoRequest).isSuccess()) throw new AssertionError("Демонтаж demo не виконано.");
        DamageService demoDamage = new DamageService(demoRepository);
        if (!demoDamage.reportDamage(demoRequest, "LIGHT-002", "Подряпина корпусу").isSuccess()) throw new AssertionError("Пошкодження demo не зареєстровано.");
        if (demoRequest.getDamageReports().size() != 1 || !"Подряпина корпусу".equals(demoRequest.getDamageReports().get(0).getDescription())) {
            throw new AssertionError("Невірний звіт пошкодження.");
        }
        if (!demoDamage.markItemInspected(demoRequest, "LIGHT-001").isSuccess()) throw new AssertionError("LIGHT-001 не перевірено.");
        if (demoDamage.markItemInspected(demoRequest, "LIGHT-001").isSuccess()) throw new AssertionError("Повторну перевірку має бути відхилено.");
        if (!demoSet.completeReturn(demoRequest).isSuccess()) throw new AssertionError("Повне demo-повернення не завершено.");
        if (demoRequest.getStatus() != RentalRequestStatus.COMPLETED) throw new AssertionError("Очікувано COMPLETED.");

        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("LIGHT", "Світло", "Світло");
        EquipmentItem item = new EquipmentItem("LIGHT-1");
        equipment.addItem(item);
        repository.addEquipment(equipment);
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(2)), new FakePositionStorageService());
        request.addPosition(new RequestPosition(equipment, 1));
        repository.save(request);
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        if (!setService.formSet(request).isSuccess()) throw new AssertionError("Комплект не сформовано.");
        if (!new InstallationService().startInstallation(request).isSuccess()) throw new AssertionError("Монтаж не розпочато.");
        if (!new InstallationService().completeInstallation(request).isSuccess()) throw new AssertionError("Монтаж не завершено.");
        if (!new InstallationService().startDismantling(request).isSuccess()) throw new AssertionError("Демонтаж не виконано.");

        DamageService damage = new DamageService(repository);
        if (damage.reportDamage(request, "LIGHT-1", " ").isSuccess()) throw new AssertionError("Порожній опис має бути відхилений.");
        if (!damage.reportDamage(request, "LIGHT-1", "Зламаний корпус").isSuccess()) throw new AssertionError("Пошкодження не зареєстровано.");
        if (item.getStatus() != EquipmentItemStatus.DAMAGED) throw new AssertionError("Одиниця не пошкоджена.");
        if (!setService.completeReturn(request).isSuccess()) throw new AssertionError("Повернення не завершено.");
        System.out.println("DamageServiceTest: успішно.");
    }
}
