package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;
import java.time.LocalDate;

/** Перевірки реєстрації пошкодження. */
public class DamageServiceTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("LIGHT", "Світло", "Світло");
        EquipmentItem item = new EquipmentItem("LIGHT-1");
        equipment.addItem(item);
        repository.addEquipment(equipment);
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(2)));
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
