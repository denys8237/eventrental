package com.eventrental.tests.unit;

import com.eventrental.model.RentalRequestResult;
import com.eventrental.view.EventRentalWebView;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.tests.support.FakePositionStorageService;

import java.time.LocalDate;

/** Перевіряє чисте перетворення предметних результатів на HTTP-контракт. */
public class EventRentalWebViewTest {
    public static void run() {
        EventRentalWebView view = new EventRentalWebView();
        RentalRequest request = new RentalRequest(
                new Event("Вигляд", "Київ", LocalDate.now().plusDays(1)),
                new FakePositionStorageService());
        if (view.read(request.readPositions()).statusCode() != 200) {
            throw new AssertionError("Успішне читання має давати HTTP 200.");
        }
        if (view.read(RentalRequestResult.STORAGE_FAILURE).statusCode() != 500) {
            throw new AssertionError("Відмова сховища читання має давати HTTP 500.");
        }
        if (view.mutation(RentalRequestResult.POSITION_ADDED).statusCode() != 201
                || view.mutation(RentalRequestResult.POSITION_UPDATED).statusCode() != 200
                || view.mutation(RentalRequestResult.POSITION_DELETED).statusCode() != 200
                || view.mutation(RentalRequestResult.NOT_FOUND).statusCode() != 404
                || view.mutation(RentalRequestResult.STATE_CHANGE_FORBIDDEN).statusCode() != 409
                || view.mutation(RentalRequestResult.STORAGE_FAILURE).statusCode() != 500) {
            throw new AssertionError("Вигляд має відображати всі предметні види у коди HTTP.");
        }
        if (view.malformedRequest().statusCode() != 400
                || view.internalServerError().statusCode() != 500
                || !view.internalServerError().data().get("message").toString().contains("помилка сервера")) {
            throw new AssertionError("Вигляд має створювати українські відповіді для помилок запиту й сервера.");
        }
        System.out.println("EventRentalWebViewTest: успішно.");
    }
}
