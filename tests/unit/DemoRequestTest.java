package com.eventrental.tests;

import com.eventrental.demo.DemoData;
import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.role.Organizer;
import com.eventrental.service.*;

import java.time.LocalDate;

/** Перевірка майбутньої demo-заявки та позиції LIGHT = 2. */
public class DemoRequestTest {
    public static void run() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        DemoData.initialize(repository);
        AvailabilityService availability = new InMemoryAvailabilityService(repository);
        RentalRequestService requests = new RentalRequestService(repository, repository);
        Organizer organizer = new Organizer("ORG-DEMO", "Організатор демо", requests, availability);
        Event event = new Event("Демо захід", "Навчальна студія", LocalDate.now().plusDays(1));
        if (!organizer.createRequest(event).isSuccess()) throw new AssertionError("Demo-заявку не створено.");
        RentalRequest request = repository.findAll().get(0);
        request.setOrganizerName("Організатор демо");
        if (!organizer.addPosition(request, "LIGHT", 2).isSuccess()) throw new AssertionError("Позицію LIGHT = 2 не додано.");
        if (!request.getEvent().getEventDate().equals(LocalDate.now().plusDays(1))) throw new AssertionError("Дата має бути наступним календарним днем.");
        if (!"Організатор демо".equals(request.getOrganizerName())) throw new AssertionError("Невірний організатор demo.");
        if (request.getPositions().size() != 1 || request.getPositions().get(0).getRequestedQuantity() != 2) {
            throw new AssertionError("Очікується рівно одна позиція LIGHT = 2.");
        }
        System.out.println("DemoRequestTest: успішно.");
    }
}
