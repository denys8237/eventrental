package com.eventrental.service;

import com.eventrental.model.*;
import com.eventrental.repository.RentalRequestRepository;
import java.util.*;

/** Перевіряє доступність конкретних одиниць на дату заявкм. */
public class InMemoryAvailabilityService implements AvailabilityService
{
    private final RentalRequestRepository requestRepository;

    public InMemoryAvailabilityService(RentalRequestRepository requestRepository)
    {
        this.requestRepository = requestRepository;
    }

    @Override
    public Map<String, Integer> checkAvailability(RentalRequest request)
    {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (RequestItem position : request.getPositions())
        {
            int available = 0;
            java.util.List<EquipmentItem> sortedItems = new java.util.ArrayList<>(position.getEquipment().getItems());
            sortedItems.sort(java.util.Comparator.comparing(EquipmentItem::getItemId));
            for (EquipmentItem item : sortedItems)
            {
                if (item.getStatus() != EquipmentItemStatus.AVAILABLE) continue;
                boolean reserved = false;
                for (RentalRequest other : requestRepository.findAll())
                {
                    if (other.getId().equals(request.getId())) continue;
                    if (!other.getEvent().getEventDate().equals(request.getEvent().getEventDate())) continue;
                    if (other.getEquipmentSet() != null && other.getEquipmentSet().getItems().contains(item)) reserved = true;
                }
                if (!reserved) available++;
            }
            result.put(position.getEquipment().getId(), available);
            if (available == 0) position.setAvailabilityStatus(AvailabilityStatus.UNAVAILABLE);
            else if (available < position.getRequestedQuantity()) position.setAvailabilityStatus(AvailabilityStatus.PARTIALLY_AVAILABLE);
            else position.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        }
        return result;
    }
}
