package com.eventrental.tests.support;

import com.eventrental.model.RentalRequest;
import com.eventrental.model.RequestPosition;
import com.eventrental.service.PositionStorageException;
import com.eventrental.service.PositionStorageService;
import com.eventrental.service.RequestPositionRow;

import java.util.ArrayList;
import java.util.List;

/** Test-only in-memory substitute for position persistence. */
public class FakePositionStorageService implements PositionStorageService {
    private final List<RequestPositionRow> rows = new ArrayList<>();
    private RuntimeException saveFailure;
    private RuntimeException readFailure;
    private RuntimeException updateFailure;
    private RuntimeException deleteFailure;

    @Override
    public void prepareCurrentDataSet() {
        // Підготовка не очищає збережені рядки.
    }

    @Override
    public void savePosition(RentalRequest request, RequestPosition position) {
        if (saveFailure != null) {
            RuntimeException failure = saveFailure;
            saveFailure = null;
            if (failure instanceof PositionStorageException storageException) throw storageException;
            throw failure;
        }
        rows.add(new RequestPositionRow(request.getId().toString(),
                position.getEquipment().getId(), position.getEquipment().getName(),
                position.getRequestedQuantity(), position.getAvailabilityStatus().name()));
    }

    @Override
    public List<RequestPositionRow> readPositions() {
        if (readFailure != null) throw readFailure;
        return List.copyOf(rows);
    }

    @Override
    public void updatePosition(String equipmentCode, RequestPosition position) {
        if (updateFailure != null) {
            RuntimeException failure = updateFailure;
            updateFailure = null;
            throw failure;
        }
        for (int i = 0; i < rows.size(); i++) {
            RequestPositionRow row = rows.get(i);
            if (equipmentCode.equals(row.equipmentCode())) {
                rows.set(i, new RequestPositionRow(row.rentalRequestId(), equipmentCode,
                        position.getEquipment().getName(), position.getRequestedQuantity(),
                        position.getAvailabilityStatus().name()));
                return;
            }
        }
        throw new PositionStorageException("Позицію не знайдено.", new IllegalStateException());
    }

    @Override
    public void deletePosition(String equipmentCode) {
        if (deleteFailure != null) {
            RuntimeException failure = deleteFailure;
            deleteFailure = null;
            throw failure;
        }
        boolean removed = rows.removeIf(row -> equipmentCode.equals(row.equipmentCode()));
        if (!removed) throw new PositionStorageException("Позицію не знайдено.", new IllegalStateException());
    }

    public void failNextSave(String message) {
        saveFailure = new PositionStorageException(message, new IllegalStateException(message));
    }

    public void failReads(String message) {
        readFailure = new PositionStorageException(message, new IllegalStateException(message));
    }

    public void failReadsUnexpectedly(String message) {
        readFailure = new IllegalStateException(message);
    }

    public void failNextUpdate(String message) {
        updateFailure = new PositionStorageException(message, new IllegalStateException(message));
    }

    public void failNextDelete(String message) {
        deleteFailure = new PositionStorageException(message, new IllegalStateException(message));
    }
}
