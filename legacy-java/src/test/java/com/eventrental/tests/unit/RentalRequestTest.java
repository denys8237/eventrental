package com.eventrental.tests.unit;

import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.model.RentalRequestResult;
import com.eventrental.model.RentalRequestStatus;
import com.eventrental.model.RequestPosition;
import com.eventrental.service.PositionStorageException;
import com.eventrental.service.RequestPositionRow;
import com.eventrental.tests.support.FakePositionStorageService;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;

/** Перевіряє порядок предметних правил, CRUD та атомарність змін заявки. */
public class RentalRequestTest {
    public static void run() {
        FakePositionStorageService storage = new FakePositionStorageService();
        RentalRequest request = new RentalRequest(
                new Event("Тест", "Київ", LocalDate.now().plusDays(1)), storage);
        if (request.getStatus() != RentalRequestStatus.NEW
                || !"Організатор демо".equals(request.getOrganizerName())) {
            throw new AssertionError("Нова заявка має починатися в NEW з початковим організатором.");
        }
        assertRejected(request.addRequestPosition(raw(null, null, "wrong", "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "equipmentCode");
        assertRejected(request.addRequestPosition(raw("LIGHT", " ", "wrong", "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "equipmentName");
        assertRejected(request.addRequestPosition(raw("LIGHT", "Світло", new BigInteger("4294967297"), "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "requestedQuantity");
        assertRejected(request.addRequestPosition(raw("LIGHT", "Світло", "5", "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "requestedQuantity");
        assertRejected(request.addRequestPosition(raw("LIGHT", "Світло", 5, "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "availabilityStatus");

        assertKind(request.addRequestPosition(raw("LIGHT", "Світло", 2, "AVAILABLE")),
                RentalRequestResult.Kind.POSITION_ADDED);
        List<RequestPositionRow> savedRows = storage.readPositions();
        var savedPositions = request.getPositions();
        storage.failNextSave("диск недоступний");
        try {
            request.addPosition(new com.eventrental.model.RequestPosition(
                    new com.eventrental.model.Equipment("FAIL", "Не збережено", "Тест"), 1));
            throw new AssertionError("Відмова сховища має перервати перевіряючий addPosition.");
        } catch (PositionStorageException expected) {
            assertUnchanged(request, storage, savedRows, savedPositions);
        }

        assertRejected(request.addRequestPosition(raw("LIGHT", "Інше світло", 3, "UNAVAILABLE")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "LIGHT");
        assertUnchanged(request, storage, savedRows, savedPositions);

        assertRejected(request.updateRequestPosition("MISSING",
                        raw(null, null, "bad", "UNKNOWN")),
                RentalRequestResult.Kind.NOT_FOUND, "MISSING");
        assertRejected(request.updateRequestPosition("LIGHT",
                        raw("OTHER", "", "bad", "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "equipmentName");
        assertRejected(request.updateRequestPosition("LIGHT",
                        raw("OTHER", "Нова назва", "bad", "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "requestedQuantity");
        assertRejected(request.updateRequestPosition("LIGHT",
                        raw("OTHER", "Нова назва", 4, "UNKNOWN")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "availabilityStatus");
        assertRejected(request.updateRequestPosition("LIGHT",
                        raw("OTHER", "Нова назва", 4, "AVAILABLE")),
                RentalRequestResult.Kind.VALIDATION_FAILURE, "Код обладнання");
        assertUnchanged(request, storage, savedRows, savedPositions);

        assertKind(request.updateRequestPosition("LIGHT",
                        RequestPosition.fromRequestValues("LIGHT", "Нове світло", 4, "PARTIALLY_AVAILABLE", false)),
                RentalRequestResult.Kind.POSITION_UPDATED);
        if (!"Нове світло".equals(storage.readPositions().get(0).equipmentName())
                || request.getPositions().size() != 1
                || !"Нове світло".equals(request.getPositions().get(0).getEquipment().getName())) {
            throw new AssertionError("PUT без коду тіла має оновити сховище й колекцію.");
        }

        List<RequestPositionRow> beforeStorageFailure = storage.readPositions();
        var beforeStorageFailurePositions = request.getPositions();
        storage.failNextUpdate("imitation");
        assertKind(request.updateRequestPosition("LIGHT",
                        RequestPosition.fromRequestValues("LIGHT", "Не збережено", 4, "AVAILABLE")),
                RentalRequestResult.Kind.STORAGE_FAILURE);
        assertUnchanged(request, storage, beforeStorageFailure, beforeStorageFailurePositions);

        request.setStatus(RentalRequestStatus.COMPLETED);
        assertKind(request.addRequestPosition(raw("NEW", "Нове", 1, "AVAILABLE")),
                RentalRequestResult.Kind.STATE_CHANGE_FORBIDDEN);
        assertKind(request.updateRequestPosition("MISSING",
                        raw(null, null, "bad", "UNKNOWN")),
                RentalRequestResult.Kind.STATE_CHANGE_FORBIDDEN);
        assertKind(request.removeRequestPosition("MISSING"),
                RentalRequestResult.Kind.STATE_CHANGE_FORBIDDEN);
        request.setStatus(RentalRequestStatus.NEW);

        assertKind(request.removeRequestPosition("MISSING"), RentalRequestResult.Kind.NOT_FOUND);
        storage.failNextDelete("imitation");
        assertKind(request.removeRequestPosition("LIGHT"), RentalRequestResult.Kind.STORAGE_FAILURE);
        if (storage.readPositions().size() != 1 || request.getPositions().size() != 1) {
            throw new AssertionError("Помилка видалення не має змінювати сховище чи колекцію.");
        }
        assertKind(request.removeRequestPosition("LIGHT"), RentalRequestResult.Kind.POSITION_DELETED);
        if (!storage.readPositions().isEmpty() || !request.getPositions().isEmpty()) {
            throw new AssertionError("DELETE має оновити сховище й колекцію.");
        }

        assertConstructorValidation();
        System.out.println("RentalRequestTest: успішно.");
    }

    private static RequestPosition raw(Object code, Object name, Object quantity, Object status) {
        return RequestPosition.fromRequestValues(code, name, quantity, status);
    }

    private static void assertRejected(RentalRequestResult result, RentalRequestResult.Kind kind, String detail) {
        assertKind(result, kind);
        if (detail != null && !result.getMessage().contains(detail)) {
            throw new AssertionError("Пояснення має називати причину: " + detail);
        }
    }

    private static void assertKind(RentalRequestResult result, RentalRequestResult.Kind expected) {
        if (result.getKind() != expected) {
            throw new AssertionError("Очікувався результат " + expected + ", отримано " + result.getKind());
        }
    }

    private static void assertUnchanged(RentalRequest request, FakePositionStorageService storage,
                                        List<RequestPositionRow> expectedRows,
                                        List<com.eventrental.model.RequestPosition> expectedPositions) {
        if (!expectedRows.equals(storage.readPositions()) || !expectedPositions.equals(request.getPositions())) {
            throw new AssertionError("Відмова не має змінювати дані або колекцію заявки.");
        }
    }

    private static void assertConstructorValidation() {
        try {
            new RentalRequest(new Event("Минуле", "Київ", LocalDate.now().minusDays(1)),
                    new FakePositionStorageService());
            throw new AssertionError("Дата в минулому має бути відхилена.");
        } catch (IllegalArgumentException expected) {
            if (!expected.getMessage().contains("пізніше")) {
                throw new AssertionError("Невірна причина відмови для дати.", expected);
            }
        }
        try {
            new RentalRequest(new Event("Сьогодні", "Київ", LocalDate.now()),
                    new FakePositionStorageService());
            throw new AssertionError("Сьогоднішня дата має бути відхилена.");
        } catch (IllegalArgumentException expected) {
            if (!expected.getMessage().contains("пізніше")) {
                throw new AssertionError("Невірна причина відмови для дати.", expected);
            }
        }
    }
}
