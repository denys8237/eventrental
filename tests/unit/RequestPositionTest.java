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
        RequestPosition light = new RequestPosition(new Equipment("LIGHT", "Світло", "Світло"), 2);
        if (!"LIGHT".equals(light.getEquipment().getId()) || light.getRequestedQuantity() != 2) {
            throw new AssertionError("Позиця demo має містити LIGHT = 2.");
        }
        System.out.println("RequestPositionTest: успішно.");
    }
}
