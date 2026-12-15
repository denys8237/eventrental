package com.eventrental.tests;

import com.eventrental.model.*;
import com.eventrental.service.InstallationService;
import com.eventrental.tests.support.FakePositionStorageService;
import java.time.LocalDate;

/** Перевірки допустимих і недопустимих переходів станів. */
public class RentalRequestStateTest {
    public static void run() {
        RentalRequest request = new RentalRequest(new Event("Захід", "Київ", LocalDate.now().plusDays(1)), new FakePositionStorageService());
        if (request.getState().canStartInstallation()) throw new AssertionError("Монтаж до комплекту має бути заборонений.");
        if (!request.getState().canFormEquipmentSet()) throw new AssertionError("Комплектування у NEW має бути дозволене.");
        try {
            new InstallationService().startInstallation(request);
        } catch (RuntimeException e) {
            throw new AssertionError("Недопустимий перехід має повернути OperationResult, а не викидати виняток.");
        }
        if (request.getStatus() != RentalRequestStatus.NEW) throw new AssertionError("Недопустимий монтаж має залишити NEW.");
        try {
            request.getState().startDismantling(request);
            throw new AssertionError("Демонтаж до монтажу має бути заборонений.");
        } catch (IllegalStateException expected) {
        }
        System.out.println("RentalRequestStateTest: успішно.");
    }
}
