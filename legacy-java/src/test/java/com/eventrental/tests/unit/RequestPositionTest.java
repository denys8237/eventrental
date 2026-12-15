package com.eventrental.tests;

import com.eventrental.model.Equipment;
import com.eventrental.model.RequestPosition;
import com.eventrental.model.Event;
import com.eventrental.model.RentalRequest;
import com.eventrental.service.RequestPositionRow;
import com.eventrental.tests.support.FakePositionStorageService;
import java.time.LocalDate;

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
            throw new AssertionError("Позиція має містити LIGHT = 2.");
        }
        RequestPosition malformed = RequestPosition.fromRequestValues(
                null, "", "не число", "НЕВІДОМИЙ");
        if (malformed == null || malformed.getRequestEquipmentCode() != null
                || !"".equals(malformed.getRequestEquipmentName())
                || !"не число".equals(malformed.getRequestQuantity())
                || !"НЕВІДОМИЙ".equals(malformed.getRequestAvailabilityStatus())) {
            throw new AssertionError("Фабрика має зберегти необроблені значення без перевірки.");
        }
        FakePositionStorageService storage = new FakePositionStorageService();
        RentalRequest request = new RentalRequest(
                new Event("Атрибути", "Київ", LocalDate.now().plusDays(1)), storage);
        request.addPosition(light);
        RequestPositionRow row = storage.readPositions().get(0);
        if (!request.getId().toString().equals(row.rentalRequestId())
                || !"LIGHT".equals(row.equipmentCode()) || !"Світло".equals(row.equipmentName())
                || row.requestedQuantity() != 2 || !"UNAVAILABLE".equals(row.availabilityStatus())) {
            throw new AssertionError("П'ять атрибутів збереженої позиції не відповідають джерелам.");
        }
        System.out.println("RequestPositionTest: успішно.");
    }
}
