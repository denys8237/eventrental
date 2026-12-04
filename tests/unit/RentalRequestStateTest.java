package com.eventrental.tests;

import com.eventrental.model.*;
import java.time.LocalDate;

/** Перевірки допустимих і недопустимих переходів станів. */
public class RentalRequestStateTest {
    public static void run() {
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(1)));
        if (request.getState().canStartInstallation()) throw new AssertionError("Монтаж до комплекту має бути заборонений.");
        if (!request.getState().canFormEquipmentSet()) throw new AssertionError("Комплектування у NEW має бути дозволене.");
        try {
            request.getState().startDismantling(request);
            throw new AssertionError("Демонтаж до монтажу має бути заборонений.");
        } catch (IllegalStateException expected) {
        }
        System.out.println("RentalRequestStateTest: успішно.");
    }
}
