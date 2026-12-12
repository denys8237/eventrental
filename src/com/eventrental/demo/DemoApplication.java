package com.eventrental.demo;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.role.Installer;
import com.eventrental.role.Organizer;
import com.eventrental.role.RentalManager;
import com.eventrental.service.*;

import java.time.LocalDate;
import java.util.Map;

/** Координує безінтерактивний демонстраційний життєвий цикл заявки. */
public class DemoApplication {
    private final InMemoryRentalRepository repository;
    private final AvailabilityService availabilityService;
    private final EquipmentSetService equipmentSetService;
    private final DamageService damageService;
    private final InstallationService installationService;
    private final RentalRequestService rentalRequestService;
    private final Organizer organizer;
    private final RentalManager rentalManager;
    private final Installer installer;

    public DemoApplication(InMemoryRentalRepository repository) {
        if (repository == null) throw new IllegalArgumentException("Репозиторій обов'язковий.");
        this.repository = repository;
        availabilityService = new InMemoryAvailabilityService(repository);
        equipmentSetService = new EquipmentSetService(repository, repository, availabilityService);
        damageService = new DamageService(repository);
        installationService = new InstallationService();
        rentalRequestService = new RentalRequestService(repository, repository);
        organizer = new Organizer("ORG-DEMO", "Організатор демо", rentalRequestService, availabilityService);
        rentalManager = new RentalManager("MGR-DEMO", "Менеджер прокату", availabilityService,
                equipmentSetService, damageService);
        installer = new Installer("INS-DEMO", "Монтажник", installationService, availabilityService);
    }

    public void run() {
        System.out.println("=== 1. Заявка організатора ===");
        Event event = new Event("Демо захід", "Навчальна студія", LocalDate.now().plusDays(1));
        OperationResult created = organizer.createRequest(event);
        printOperation(created);
        if (!created.isSuccess()) return;

        RentalRequest request = repository.findAll().stream()
                .filter(value -> value.getEvent().equals(event))
                .findFirst().orElseThrow();
        request.setOrganizerName("Організатор демо");

        OperationResult position = organizer.addPosition(request, "LIGHT", 2);
        printOperation(position);
        if (!position.isSuccess()) return;
        System.out.println("УСПІХ: Створено заявку. ID: " + request.getId()
                + "; LIGHT = 2; Організатор: " + request.getOrganizerName() + "; стан: " + request.getStatus() + ".");

        System.out.println();
        System.out.println("=== 2. Перевірка доступності менеджером ===");
        Map<String, Integer> available = rentalManager.checkAvailability(request);
        int availableLight = available.getOrDefault("LIGHT", 0);
        System.out.println("УСПІХ: Перевірено доступність. LIGHT доступно до резервування: "
                + availableLight + ".");

        OperationResult setResult = rentalManager.formEquipmentSet(request);
        printOperation(setResult);
        if (!setResult.isSuccess()) return;
        EquipmentSet set = request.getEquipmentSet();
        StringBuilder items = new StringBuilder();
        for (EquipmentItem item : set.getItems()) {
            if (items.length() > 0) items.append(", ");
            items.append(item.getItemId());
        }
        System.out.println("УСПІХ: Сформовано комплект. Одиниці: " + items
                + "; стан: " + request.getStatus() + ".");
        EquipmentItem remaining = repository.findItemById("LIGHT-003").orElseThrow();
        System.out.println("УСПІХ: LIGHT-003 залишилася поза комплектом і доступна: "
                + (remaining.getStatus() == EquipmentItemStatus.AVAILABLE ? "так" : "ні") + ".");

        System.out.println();
        System.out.println("=== Спроба недопустимого переходу стану ===");
        RentalRequest invalidRequest = new RentalRequest(event);
        invalidRequest.setOrganizerName("Організатор демо");
        repository.save(invalidRequest);
        OperationResult invalidInstallation = installer.startInstallation(invalidRequest);
        printOperation(invalidInstallation);

        System.out.println();
        System.out.println("=== 3. Монтаж і демонтаж монтажником ===");
        printOperation(installer.startInstallation(request));
        printOperation(installer.completeInstallation(request));
        printOperation(installer.startDismantling(request));
        System.out.println("УСПІХ: Поточний стан заявки: " + request.getStatus() + ".");

        System.out.println();
        System.out.println("=== 4. Фіксація пошкоджень після повернення ===");
        printOperation(rentalManager.reportDamage(request, "LIGHT-002", "Подряпина корпусу"));
        printOperation(rentalManager.completeReturnWithInspection(request, "LIGHT-001"));
    }

    private void printOperation(OperationResult result) {
        if (result.isSuccess()) {
            System.out.println("УСПІХ: " + result.getMessage());
        } else {
            System.out.println("ВІДМОВА: " + result.getMessage());
        }
    }

}
