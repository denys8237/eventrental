package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.service.*;

import java.time.LocalDate;
import java.util.Map;

/** Прості unit-перевірки предметної логіки. */
public class EventRentalUnitTest {
    public static void run() {
        rejectPastDate();
        rejectEmptyPositionQuantity();
        rejectIncompleteSet();
        registerAndCompleteDamageFlow();
        System.out.println("Unit тестування: успішно.");
    }

    private static void rejectPastDate() {
        try {
            new RentalRequest(new Event("Тест", "Київ", LocalDate.now().minusDays(1)));
            throw new AssertionError("Минута дата повинна бути відхилена.");
        } catch (IllegalArgumentException expected) { }
    }

    private static void rejectEmptyPositionQuantity() {
        Equipment equipment = new Equipment("EQ", "Проектор", "Відео");
        try {
            new RequestPosition(equipment, 0);
            throw new AssertionError("Кількість 0 повинна бути відхилена.");
        } catch (IllegalArgumentException expected) { }
    }

    private static void rejectIncompleteSet() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        Equipment equipment = new Equipment("SPEAK", "Акустика", "Звук");
        equipment.addItem(new EquipmentItem("SPEAK-1"));
        repository.addEquipment(equipment);
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(1)));
        request.addPosition(new RequestPosition(equipment, 2));
        repository.save(request);
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availability);
        OperationResult result = setService.formSet(request);
        if (result.isSuccess()) throw new AssertionError("Неповний комплект мав бути відхилений.");
    }

    private static void registerAndCompleteDamageFlow() {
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

        InstallationService installation = new InstallationService();
        if (!installation.startInstallation(request).isSuccess()) throw new AssertionError("Монтаж не розпочато.");
        if (!installation.completeInstallation(request).isSuccess()) throw new AssertionError("Монтаж не завершено.");
        if (!installation.startDismantling(request).isSuccess()) throw new AssertionError("Демонтаж не виконано.");

        DamageService damage = new DamageService(repository);
        if (!damage.reportDamage(request, "LIGHT-1", "Зламаний корпус").isSuccess()) throw new AssertionError("Пошкодження не зареєстровано.");
        if (!setService.completeReturn(request).isSuccess()) throw new AssertionError("Повернення не завершено.");
        if (item.getStatus() != EquipmentItemStatus.DAMAGED) throw new AssertionError("Одиниця не пошкоджена.");
        if (request.getStatus() != RentalRequestStatus.COMPLETED) throw new AssertionError("Заявка не завершена.");
    }
}
