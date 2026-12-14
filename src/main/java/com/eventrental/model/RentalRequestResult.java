package com.eventrental.model;

import java.util.List;

/** Типізований результат предметної операції над позиціями заявки. */
public final class RentalRequestResult {
    public enum Kind {
        READ_SUCCESS,
        POSITION_ADDED,
        POSITION_UPDATED,
        POSITION_DELETED,
        VALIDATION_FAILURE,
        NOT_FOUND,
        STATE_CHANGE_FORBIDDEN,
        STORAGE_FAILURE
    }

    public static final RentalRequestResult POSITION_ADDED =
            new RentalRequestResult(Kind.POSITION_ADDED, "Позицію додано.", List.of());
    public static final RentalRequestResult POSITION_UPDATED =
            new RentalRequestResult(Kind.POSITION_UPDATED, "Позицію виправлено.", List.of());
    public static final RentalRequestResult POSITION_DELETED =
            new RentalRequestResult(Kind.POSITION_DELETED, "Позицію видалено.", List.of());
    public static final RentalRequestResult NOT_FOUND =
            new RentalRequestResult(Kind.NOT_FOUND, "Позицію не знайдено.", List.of());
    public static final RentalRequestResult STATE_CHANGE_FORBIDDEN =
            new RentalRequestResult(Kind.STATE_CHANGE_FORBIDDEN,
                    "Зміну позицій можна виконувати лише у стані NEW.", List.of());
    public static final RentalRequestResult STORAGE_FAILURE =
            new RentalRequestResult(Kind.STORAGE_FAILURE, "Не вдалося змінити дані.", List.of());

    private final Kind kind;
    private final String message;
    private final List<RequestPosition> positions;

    private RentalRequestResult(Kind kind, String message, List<RequestPosition> positions) {
        this.kind = kind;
        this.message = message;
        this.positions = List.copyOf(positions);
    }

    public static RentalRequestResult readSuccess(List<RequestPosition> positions) {
        return new RentalRequestResult(Kind.READ_SUCCESS, "Позиції прочитано.", positions);
    }

    public static RentalRequestResult validationFailure(String message) {
        return new RentalRequestResult(Kind.VALIDATION_FAILURE, message, List.of());
    }

    public static RentalRequestResult positionNotFound(String equipmentCode) {
        return new RentalRequestResult(Kind.NOT_FOUND,
                "Позицію з кодом обладнання " + equipmentCode + " не знайдено.", List.of());
    }

    public Kind getKind() {
        return kind;
    }

    public String getMessage() {
        return message;
    }

    public List<RequestPosition> getPositions() {
        return positions;
    }
}
