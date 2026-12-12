package com.eventrental.tests;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestStatus;
import java.time.LocalDate;

/** Перевірки створення та валідації заявки. */
public class RentalRequestTest {
    public static void run() {
        try {
            new RentalRequest(new Event("Тест", "Київ", LocalDate.now().minusDays(1)));
            throw new AssertionError("Минула дата повинна бути відхилена.");
        } catch (IllegalArgumentException expected) {
        }
        try {
            new RentalRequest(new Event("Сьогоднішній захід", "Київ", LocalDate.now()));
            throw new AssertionError("Сьогоднішня дата має бути відхилена.");
        } catch (IllegalArgumentException expected) {
        }
        RentalRequest future = new RentalRequest(new Event("Майбутній захід", "Київ", LocalDate.now().plusDays(1)));
        if (future.getStatus() != RentalRequestStatus.NEW) throw new AssertionError("Нова demo-заявка має починатися з NEW.");
        if (future.getOrganizerName() == null || !"Організатор демо".equals(future.getOrganizerName())) {
            throw new AssertionError("Організатор demo має називатися «Організатор демо».");
        }
        System.out.println("RentalRequestTest: успішно.");
    }
}
