package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import com.eventrental.tests.support.FakePositionStorageService;

import java.time.LocalDate;

/** Перевірки реєстрації пошкодження та підтвердження огляду. */
public class DamageServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment light = new Equipment("LIGHT", "Світло", "Освітлення");
        EquipmentItem first = new EquipmentItem("LIGHT-001");
        EquipmentItem second = new EquipmentItem("LIGHT-002");
        EquipmentItem third = new EquipmentItem("LIGHT-003");
        light.addItem(first);
        light.addItem(second);
        light.addItem(third);
        repository.addEquipment(light);

        RentalRequest request = new RentalRequest(
                new Event("Повернення", "Київ", LocalDate.now().plusDays(1)),
                new FakePositionStorageService());
        request.addPosition(new RequestPosition(light, 2));
        repository.save(request);
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        if (!setService.formSet(request).isSuccess()) throw new AssertionError("Комплект не сформовано.");
        InstallationService installation = new InstallationService();
        if (!installation.startInstallation(request).isSuccess()
                || !installation.completeInstallation(request).isSuccess()
                || !installation.startDismantling(request).isSuccess()) {
            throw new AssertionError("Цикл монтажу й демонтажу не завершився.");
        }

        DamageService damage = new DamageService(repository);
        if (damage.reportDamage(request, "LIGHT-002", " ").isSuccess()) {
            throw new AssertionError("Порожній опис має бути відхилений.");
        }
        if (!damage.reportDamage(request, "LIGHT-002", "Подряпина корпусу").isSuccess()) {
            throw new AssertionError("Пошкодження не зареєстровано.");
        }
        if (request.getDamageReports().size() != 1
                || !"Подряпина корпусу".equals(request.getDamageReports().get(0).getDescription())
                || second.getStatus() != EquipmentItemStatus.DAMAGED) {
            throw new AssertionError("Звіт і стан пошкодженої одиниці мають зберегтися.");
        }
        if (!damage.markItemInspected(request, "LIGHT-001").isSuccess()
                || damage.markItemInspected(request, "LIGHT-001").isSuccess()) {
            throw new AssertionError("Одиницю можна оглянути лише один раз.");
        }
        if (!setService.completeReturn(request).isSuccess()
                || request.getStatus() != RentalRequestStatus.COMPLETED
                || first.getStatus() != EquipmentItemStatus.AVAILABLE
                || third.getStatus() != EquipmentItemStatus.AVAILABLE) {
            throw new AssertionError("Повернення має завершитися після всіх перевірок.");
        }
        System.out.println("DamageServiceTest: успішно.");
    }
}
