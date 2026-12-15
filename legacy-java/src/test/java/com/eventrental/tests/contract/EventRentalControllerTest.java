package com.eventrental.tests.contract;

import com.eventrental.controller.EventRentalController;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestStatus;
import com.eventrental.tests.support.FakePositionStorageService;
import com.eventrental.view.EventRentalWebView;

import java.time.LocalDate;

/** Перевіряє передачу необроблених значень контролером лише моделі та вигляду. */
public class EventRentalControllerTest {
    public static void run() {
        FakePositionStorageService storage = new FakePositionStorageService();
        RentalRequest request = new RentalRequest(
                new Event("Контрольний захід", "Київ", LocalDate.now().plusDays(1)), storage);
        EventRentalController controller = new EventRentalController(request, new EventRentalWebView());

        if (controller.create("", "", 2, "AVAILABLE").statusCode() != 400
                || !controller.create("", "", 2, "AVAILABLE").data().get("message")
                        .toString().contains("equipmentCode")) {
            throw new AssertionError("Порожні значення мають передаватися моделі для R1.");
        }
        if (controller.create("LIGHT", "Світло", 2.5, "AVAILABLE").statusCode() != 400
                || controller.create("LIGHT", "Світло", "5", "AVAILABLE").statusCode() != 400
                || controller.create("LIGHT", "Світло", 4294967297L, "AVAILABLE").statusCode() != 400) {
            throw new AssertionError("Дробова, рядкова й велика кількість мають проходити до моделі без обрізання.");
        }
        if (controller.create("LIGHT", "Світло", 2, "AVAILABLE").statusCode() != 201) {
            throw new AssertionError("Валідні значення мають додати позицію.");
        }
        if (controller.update("LIGHT", "OTHER", true, "Нове світло", 3, "AVAILABLE").statusCode() != 400) {
            throw new AssertionError("Код тіла має перевіряти модель.");
        }
        if (controller.update("LIGHT", null, false, "Нове світло", 3, "AVAILABLE").statusCode() != 200) {
            throw new AssertionError("Відсутній код PUT має використовувати код шляху.");
        }
        if (controller.delete("UNKNOWN").statusCode() != 404
                || controller.malformedRequest().statusCode() != 400) {
            throw new AssertionError("Відсутню позицію та malformed JSON має відображати MVC.");
        }
        request.setStatus(RentalRequestStatus.COMPLETED);
        if (controller.create("NEW", "Нова позиція", 1, "AVAILABLE").statusCode() != 409) {
            throw new AssertionError("Заборонений стан має давати HTTP 409.");
        }
        System.out.println("EventRentalControllerTest: успішно.");
    }
}
