package com.eventrental.view;

import com.eventrental.model.RentalRequestResult;
import com.eventrental.model.RequestPosition;

import java.util.LinkedHashMap;
import java.util.Map;

/** Перетворює типізовані предметні результати на HTTP-відповіді. */
public class EventRentalWebView {
    public EventRentalWebResponse read(RentalRequestResult result) {
        if (result.getKind() != RentalRequestResult.Kind.READ_SUCCESS) {
            return message(500, "Не вдалося прочитати дані.");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("positions", result.getPositions().stream().map(this::positionData).toList());
        return new EventRentalWebResponse(200, data);
    }

    public EventRentalWebResponse mutation(RentalRequestResult result) {
        return switch (result.getKind()) {
            case POSITION_ADDED -> message(201, result.getMessage());
            case POSITION_UPDATED, POSITION_DELETED -> message(200, result.getMessage());
            case VALIDATION_FAILURE -> message(400, result.getMessage());
            case NOT_FOUND -> message(404, result.getMessage());
            case STATE_CHANGE_FORBIDDEN -> message(409, result.getMessage());
            case STORAGE_FAILURE -> message(500, "Не вдалося змінити дані.");
            case READ_SUCCESS -> message(500, "Не вдалося змінити дані.");
        };
    }

    public EventRentalWebResponse malformedRequest() {
        return message(400, "Некоректне JSON-тіло запиту.");
    }

    public EventRentalWebResponse internalServerError() {
        return message(500, "Сталася неочікувана помилка сервера.");
    }

    private Map<String, Object> positionData(RequestPosition position) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("equipmentCode", position.getEquipment().getId());
        data.put("equipmentName", position.getEquipment().getName());
        data.put("requestedQuantity", position.getRequestedQuantity());
        data.put("availabilityStatus", position.getAvailabilityStatus().name());
        return data;
    }

    private EventRentalWebResponse message(int status, String text) {
        return new EventRentalWebResponse(status, Map.of("message", text));
    }
}
