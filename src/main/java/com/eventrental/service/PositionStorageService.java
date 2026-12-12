package com.eventrental.service;

import com.eventrental.model.RequestPosition;
import java.util.List;

/** Абстракція збереження та читання позицій заявки. */
public interface PositionStorageService {
    void prepareCurrentDataSet();
    void savePosition(com.eventrental.model.RentalRequest request, RequestPosition position);
    List<RequestPositionRow> readPositions();
}
