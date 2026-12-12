package com.eventrental.cli;

import com.eventrental.model.*;
import com.eventrental.repository.InMemoryRentalRepository;
import com.eventrental.role.*;
import com.eventrental.service.*;
import java.time.LocalDate;
import java.util.*;

/** Консольне меню для трьох ролей системи. */
public class ConsoleApplication {
    private final InMemoryRentalRepository repository;
    private final ConsoleInput input = new ConsoleInput(new Scanner(System.in));
    private final RentalRequestFactory requestFactory;
    private final PositionStorageService positionStorageService;

    public ConsoleApplication(InMemoryRentalRepository repository, RentalRequestFactory rentalRequestFactory,
                              PositionStorageService positionStorageService) {
        if (repository == null) throw new IllegalArgumentException("Репозиторій обов'язковий.");
        if (rentalRequestFactory == null) throw new IllegalArgumentException("Фабрика заявок обов'язкова.");
        if (positionStorageService == null) throw new IllegalArgumentException("Сервіс сховища обов'язковий.");
        this.repository = repository;
        this.requestFactory = rentalRequestFactory;
        this.positionStorageService = positionStorageService;
    }

    public void run() {
        positionStorageService.prepareCurrentDataSet();
        RentalRequestService requestService = new RentalRequestService(repository, repository, requestFactory);
        AvailabilityService availabilityService = new InMemoryAvailabilityService(repository);
        DamageService damageService = new DamageService(repository);
        EquipmentSetService setService = new EquipmentSetService(repository, repository, availabilityService);
        InstallationService installationService = new InstallationService();

        Organizer organizer = new Organizer("ORG-1", "Організатор", requestService, availabilityService);
        RentalManager manager = new RentalManager("MAN-1", "Менеджер", availabilityService, setService, damageService);
        Installer installer = new Installer("INS-1", "Монтажник", installationService, availabilityService);

        System.out.println("Ласкаво просимо до системи EventRental!");
        boolean running = true;
        while (running) {
            System.out.println("\nОберіть роль: 1) Organizer, 2) RentalManager, 3) Installer, 0) Вихід");
            String role = input.readLine("Роль: ");
            switch (role) {
                case "1" -> organizerMenu(organizer, requestService);
                case "2" -> managerMenu(manager, damageService, requestService);
                case "3" -> installerMenu(installer, requestService);
                case "0" -> running = false;
                default -> System.out.println("Невідомий вибір ролі.");
            }
        }
        System.out.println("Роботу системи завершено.");
    }

    private void organizerMenu(Organizer organizer, RentalRequestService requestService) {
        boolean back = false;
        while (!back) {
            System.out.println("1 — CREATE_REQUEST, 2 — ADD_REQUEST_POSITION, 0 — Назад");
            switch (input.readLine("Команда: ")) {
                case "1" -> {
                    try {
                        String name = input.readLine("Назва заходу: ");
                        String location = input.readLine("Місце проведення: ");
                        LocalDate date = LocalDate.parse(input.readLine("Дата (YYYY-MM-DD): "));
                        OperationResult result = organizer.createRequest(new Event(name, location, date));
                        System.out.println(result.getMessage());
                        if (!result.isSuccess()) break;
                        String requestId = result.getMessage().substring(result.getMessage().lastIndexOf(' ') + 1);
                        RentalRequest request = requestService.findById(UUID.fromString(requestId)).orElse(null);
                        if (request != null) addPositionsLoop(organizer, request);
                    } catch (RuntimeException e) { System.out.println("Помилка введення даних: " + e.getMessage()); }
                }
                case "2" -> {
                    RentalRequest request = readRequest(requestService);
                    if (request != null) {
                        String equipmentId = input.readLine("ID обладнання: ");
                        int quantity = input.readInt("Кількість: ");
                        printPositionOperation(organizer.addPosition(request, equipmentId, quantity));
                    }
                }
                case "0" -> back = true;
                default -> System.out.println("Невідома команда.");
            }
        }
    }

    private void addPositionsLoop(Organizer organizer, RentalRequest request) {
        while (true) {
            String equipmentId = input.readLine("ID обладнання (SPEAK або LIGHT, пусто — завершити): ");
            if (equipmentId.isBlank()) break;
            int quantity = input.readInt("Кількість: ");
            OperationResult result = organizer.addPosition(request, equipmentId, quantity);
            printPositionOperation(result);
        }
    }

    private void printPositionOperation(OperationResult result) {
        String message = result.getMessage();
        String saveFailure = "Не вдалося зберегти позицію заявки:";
        String refusalPrefix = "ВІДМОВА: ";
        if (!result.isSuccess() && message != null
                && (message.startsWith(saveFailure) || message.startsWith(refusalPrefix + saveFailure))) {
            System.out.println(message.startsWith(refusalPrefix) ? message : refusalPrefix + message);
            return;
        }
        System.out.println(message);
    }

    private void managerMenu(RentalManager manager, DamageService damageService, RentalRequestService requestService) {
        boolean back = false;
        while (!back) {
            System.out.println("1 — CHECK_AVAILABILITY, 2 — FORM_EQUIPMENT_SET, 3 — REPORT_DAMAGE, 4 — Позначити одиницю перевіреною, 5 — COMPLETE_RETURN, 0 — Назад");
            String command = input.readLine("Команда: ");
            RentalRequest request;
            switch (command) {
                case "1", "2", "3", "4", "5" -> {
                    request = readRequest(requestService);
                    if (request == null) break;
                    if (command.equals("1")) {
                        Map<String, Integer> availability = manager.checkAvailability(request);
                        availability.forEach((id, count) -> System.out.println(id + ": доступно " + count));
                    } else if (command.equals("2")) System.out.println(manager.formEquipmentSet(request).getMessage());
                    else if (command.equals("3")) {
                        String itemId = input.readLine("ID одиниці: ");
                        String description = input.readLine("Опис пошкодження: ");
                        System.out.println(manager.reportDamage(request, itemId, description).getMessage());
                    } else if (command.equals("4")) {
                        String itemId = input.readLine("ID одиниці для перевірки: ");
                        System.out.println(damageService.markItemInspected(request, itemId).getMessage());
                    } else System.out.println(manager.completeReturn(request).getMessage());
                }
                case "0" -> back = true;
                default -> System.out.println("Невідома команда.");
            }
        }
    }

    private void installerMenu(Installer installer, RentalRequestService requestService) {
        boolean back = false;
        while (!back) {
            System.out.println("1 — START_INSTALLATION, 2 — COMPLETE_INSTALLATION, 3 — START_DISMANTLING, 0 — Назад");
            String command = input.readLine("Команда: ");
            if (command.equals("0")) back = true;
            else if (Set.of("1", "2", "3").contains(command)) {
                RentalRequest request = readRequest(requestService);
                if (request == null) continue;
                OperationResult result = switch (command) {
                    case "1" -> installer.startInstallation(request);
                    case "2" -> installer.completeInstallation(request);
                    default -> installer.startDismantling(request);
                };
                System.out.println(result.getMessage());
            } else System.out.println("Невідома команда.");
        }
    }

    private RentalRequest readRequest(RentalRequestService requestService) {
        try {
            UUID id = UUID.fromString(input.readLine("UUID заявки: "));
            Optional<RentalRequest> request = requestService.findById(id);
            if (request.isEmpty()) System.out.println("Заявку не знайдено.");
            return request.orElse(null);
        } catch (RuntimeException e) {
            System.out.println("Неправильний формат UUID заявки.");
            return null;
        }
    }
}
