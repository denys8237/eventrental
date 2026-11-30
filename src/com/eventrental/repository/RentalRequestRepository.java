package com.eventrental.repository;

import com.eventrental.model.RentalRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Контракт сховища заявок. */
public interface RentalRequestRepository {
    RentalRequest save(RentalRequest request);
    Optional<RentalRequest> findById(UUID id);
    List<RentalRequest> findAll();
}
