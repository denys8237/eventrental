package com.eventrental.tests;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestStatus;
import com.eventrental.tests.support.FakePositionStorageService;
import java.time.LocalDate;

/** Перевірки створення та валідації заявки. */
public class RentalRequestTest {
    public static void run() {
        try {
            new RentalRequest(new Event("Тест", "Київ", LocalDate.now().minusDays(1)), new FakePositionStorageService());
            throw new AssertionError("Минула дата повинна бути відхилена.");
        } catch (IllegalArgumentException expected) {
        }
        try {
            new RentalRequest(new Event("Сьогоднішній захід", "Київ", LocalDate.now()), new FakePositionStorageService());
            throw new AssertionError("Сьогоднішня дата має бути відхилена.");
        } catch (IllegalArgumentException expected) {
        }
        FakePositionStorageService storage = new FakePositionStorageService();
        RentalRequest future = new RentalRequest(new Event("Майбутній захід", "Київ", LocalDate.now().plusDays(1)), storage);
        if (future.getStatus() != RentalRequestStatus.NEW) throw new AssertionError("Нова demo-заявка має починатися з NEW.");
        if (future.getOrganizerName() == null || !"Організатор демо".equals(future.getOrganizerName())) {
            throw new AssertionError("Організатор demo має називатися «Організатор демо».");
        }
        storage.failNextSave("диск недоступний");
        try {
            future.addPosition(new com.eventrental.model.RequestPosition(
                    new com.eventrental.model.Equipment("LIGHT", "Світло", "Світло"), 2));
            throw new AssertionError("Помилка збереження має переривати додавання позиції.");
        } catch (com.eventrental.service.PositionStorageException expected) {
            if (!future.getPositions().isEmpty()) throw new AssertionError("Позиція не повинна з'явитися в пам'яті після помилки запису.");
        }
        System.out.println("RentalRequestTest: успішно.");
    }
}
