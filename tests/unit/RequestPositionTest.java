package com.eventrental.tests;

import com.eventrental.model.Equipment;
import com.eventrental.model.RequestPosition;

/** Перевірки валідації позиції заявки. */
public class RequestPositionTest {
    public static void run() {
        Equipment equipment = new Equipment("EQ", "Проектор", "Відео");
        try {
            new RequestPosition(equipment, 0);
            throw new AssertionError("Кількість 0 повинна бути відхилена.");
        } catch (IllegalArgumentException expected) {
        }
        System.out.println("RequestPositionTest: успішно.");
    }
}
