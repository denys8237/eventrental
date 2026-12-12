package com.eventrental.demo;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.role.Installer;
import com.eventrental.role.Organizer;
import com.eventrental.role.RentalManager;
import com.eventrental.service.*;
import com.eventrental.web.StaticHtmlGenerator;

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
    private final RentalRequestFactory rentalRequestFactory;
    private final PositionStorageService positionStorageService;
    private final StaticHtmlGenerator htmlGenerator;

    public DemoApplication(InMemoryRentalRepository repository, RentalRequestFactory rentalRequestFactory,
                           PositionStorageService positionStorageService, StaticHtmlGenerator htmlGenerator) {
        if (repository == null) throw new IllegalArgumentException("Репозиторій обов'язковий.");
        if (rentalRequestFactory == null) throw new IllegalArgumentException("Фабрика заявок обов'язкова.");
        this.repository = repository;
        this.rentalRequestFactory = rentalRequestFactory;
        this.positionStorageService = positionStorageService;
        this.htmlGenerator = htmlGenerator;
        availabilityService = new InMemoryAvailabilityService(repository);
        equipmentSetService = new EquipmentSetService(repository, repository, availabilityService);
        damageService = new DamageService(repository);
        installationService = new InstallationService();
        rentalRequestService = new RentalRequestService(repository, repository, rentalRequestFactory);
        organizer = new Organizer("ORG-DEMO", "Організатор демо", rentalRequestService, availabilityService);
        rentalManager = new RentalManager("MGR-DEMO", "Менеджер прокату", availabilityService,
                equipmentSetService, damageService);
        installer = new Installer("INS-DEMO", "Монтажник", installationService, availabilityService);
    }

    public boolean run() {
        if (positionStorageService != null) {
            positionStorageService.prepareCurrentDataSet();
        }
        System.out.println("=== 1. Заявка організатора ===");
        Event event = new Event("Демо захід", "Навчальна студія", LocalDate.now().plusDays(1));
        OperationResult created = organizer.createRequest(event);
        printOperation(created);
        if (!created.isSuccess()) return false;

        RentalRequest request = repository.findAll().stream()
                .filter(value -> value.getEvent().equals(event))
                .findFirst().orElseThrow();
        request.setOrganizerName("Організатор демо");

        OperationResult position = organizer.addPosition(request, "LIGHT", 2);
        if (!position.isSuccess()) {
            throw new RuntimeException("ВІДМОВА: " + position.getMessage());
        }
        printOperation(position);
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
        if (!setResult.isSuccess()) return false;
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
        RentalRequest invalidRequest = rentalRequestFactory.create(event);
        invalidRequest.setOrganizerName("Організатор демо");
        repository.save(invalidRequest);
        OperationResult invalidInstallation = installer.startInstallation(invalidRequest);
        printOperation(invalidInstallation);

        System.out.println();
        System.out.println("=== 3. Монтаж і демонтаж монтажником ===");
        OperationResult startInstallation = installer.startInstallation(request);
        printOperation(startInstallation);
        if (!startInstallation.isSuccess()) return false;
        OperationResult completeInstallation = installer.completeInstallation(request);
        printOperation(completeInstallation);
        if (!completeInstallation.isSuccess()) return false;
        OperationResult startDismantling = installer.startDismantling(request);
        printOperation(startDismantling);
        if (!startDismantling.isSuccess()) return false;
        System.out.println("УСПІХ: Поточний стан заявки: " + request.getStatus() + ".");

        System.out.println();
        System.out.println("=== 4. Фіксація пошкоджень після повернення ===");
        OperationResult damage = rentalManager.reportDamage(request, "LIGHT-002", "Подряпина корпусу");
        printOperation(damage);
        if (!damage.isSuccess()) return false;
        OperationResult returnResult = rentalManager.completeReturnWithInspection(request, "LIGHT-001");
        printOperation(returnResult);
        if (!returnResult.isSuccess()) return false;

        if (htmlGenerator != null) {
            htmlGenerator.generate();
        }
        return true;
    }

    private void printOperation(OperationResult result) {
        if (result.isSuccess()) {
            System.out.println("УСПІХ: " + result.getMessage());
        } else {
            System.out.println("ВІДМОВА: " + result.getMessage());
        }
    }

}
