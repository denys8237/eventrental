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

    @Override
    public void prepareCurrentDataSet() {
        rows.clear();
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

    public void failNextSave(String message) {
        saveFailure = new PositionStorageException(message, new IllegalStateException(message));
    }

    public void failReads(String message) {
        readFailure = new IllegalStateException(message);
    }
}
