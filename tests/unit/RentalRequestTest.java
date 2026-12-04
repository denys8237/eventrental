package com.eventrental.tests;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import java.time.LocalDate;

/** Перевірки створення та валідації заявки. */
public class RentalRequestTest {
    public static void run() {
        try {
            new RentalRequest(new Event("Тест", "Київ", LocalDate.now().minusDays(1)));
            throw new AssertionError("Минула дата повинна бути відхилена.");
        } catch (IllegalArgumentException expected) {
        }
        System.out.println("RentalRequestTest: успішно.");
    }
}
