# UML: діаграма послідовностей

```mermaid
sequenceDiagram
    autonumber
    title UML-послідовність — демонстраційний цикл прокату

    participant Main
    participant Guice
    participant Injector
    participant EventRentalModule
    participant GuiceRentalRequestFactory
    participant ChildInjector
    participant PositionStorageService
    participant SQLitePositionStorageService
    participant Connection
    participant StaticHtmlGenerator
    actor O as Організатор
    participant OS as Organizer
    participant RS as RentalRequestService
    participant RR as RentalRequest
    actor M as Менеджер прокату
    participant RM as RentalManager
    participant AS as AvailabilityService
    participant ES as EquipmentSetService
    actor I as Монтажник
    participant Installer as Installer
    participant IS as InstallationService
    participant DS as DamageService
    participant App as DemoApplication

    Main->>Guice: createInjector(new EventRentalModule())
    Guice->>EventRentalModule: configure()
    EventRentalModule->>Injector: bind(PositionStorageService).to(SQLitePositionStorageService).in(Singleton)
    EventRentalModule->>Connection: @Provides singleton Connection
    Guice-->>Main: Injector
    Main->>GuiceRentalRequestFactory: new GuiceRentalRequestFactory(injector)
    Main->>App: run(): boolean
    App->>PositionStorageService: prepareCurrentDataSet()
    PositionStorageService->>SQLitePositionStorageService: prepareCurrentDataSet()
    SQLitePositionStorageService->>Connection: CREATE TABLE IF NOT EXISTS, DELETE FROM request_positions

    rect rgb(235, 245, 255)
        Note over O,RR: 1. Заявка організатора
        O->>OS: createRequest(Event)
        OS->>RS: createRequest(Event)
        RS->>GuiceRentalRequestFactory: create(Event)
        GuiceRentalRequestFactory->>Injector: createChildInjector(bind(Event).toInstance(event))
        Injector-->>GuiceRentalRequestFactory: дочірній Injector
        GuiceRentalRequestFactory->>ChildInjector: getInstance(RentalRequest.class)
        ChildInjector->>PositionStorageService: resolve constructor dependency
        ChildInjector->>RR: @Inject RentalRequest(Event, PositionStorageService)
        RR-->>ChildInjector: RentalRequest
        ChildInjector-->>GuiceRentalRequestFactory: RentalRequest
        GuiceRentalRequestFactory-->>RS: RentalRequest
        RS-->>OS: OperationResult.success
        OS-->>O: OperationResult
        O->>OS: addPosition(request, "LIGHT", 2)
        OS->>RS: addPosition(request, "LIGHT", 2)
        RS->>RR: addPosition(RequestPosition)
        RR->>PositionStorageService: savePosition(request, position)
        PositionStorageService->>SQLitePositionStorageService: savePosition(request, position)
        SQLitePositionStorageService->>Connection: INSERT INTO request_positions
        Connection-->>SQLitePositionStorageService: запис збережено
        SQLitePositionStorageService-->>PositionStorageService: успіх
        PositionStorageService-->>RR: успіх
        RR->>RR: додати позицію до списку після збереження
        RS-->>O: OperationResult, стан NEW
    end

    rect rgb(240, 255, 240)
        Note over M,ES: 2. Перевірка доступності менеджером
        M->>RM: checkAvailability(request)
        RM->>AS: checkAvailability(request)
        AS-->>RM: доступно 3 одиниці LIGHT
        RM-->>M: Map LIGHT = 3
        M->>RM: formEquipmentSet(request)
        RM->>ES: formSet(request)
        ES->>RR: призначити LIGHT-001 і LIGHT-002
        ES->>RR: NEW -> EQUIPMENT_SET_READY
        ES-->>RM: OperationResult.success
        RM-->>M: комплект сформовано, LIGHT-003 доступна
    end

    rect rgb(255, 245, 235)
        Note over App,Installer: Окрема спроба недопустимого переходу
        App->>Installer: startInstallation(invalidRequest у NEW)
        Installer->>IS: startInstallation(invalidRequest)
        IS-->>Installer: OperationResult.failure, статус лишається NEW
        Installer-->>App: причина відмови та статус NEW
    end

    rect rgb(255, 250, 230)
        Note over I,IS: 3. Монтаж і демонтаж монтажником
        I->>Installer: startInstallation(request)
        Installer->>IS: startInstallation(request)
        IS->>RR: EQUIPMENT_SET_READY -> INSTALLATION_IN_PROGRESS
        IS-->>I: OperationResult.success
        I->>Installer: completeInstallation(request)
        Installer->>IS: completeInstallation(request)
        IS-->>I: монтаж завершено, стан не змінюється
        I->>Installer: startDismantling(request)
        Installer->>IS: startDismantling(request)
        IS->>RR: INSTALLATION_IN_PROGRESS -> AWAITING_INSPECTION
        IS-->>I: демонтаж виконано
    end

    rect rgb(255, 240, 245)
        Note over M,DS: 4. Фіксація пошкоджень після повернення
        M->>RM: reportDamage(request, "LIGHT-002", "Подряпина корпусу")
        RM->>DS: reportDamage(request, "LIGHT-002", "Подряпина корпусу")
        DS->>RR: додати DamageReport та ReturnInspection(DAMAGED)
        DS-->>RM: результат із описом пошкодження
        M->>RM: completeReturnWithInspection(request, "LIGHT-001")
        RM->>DS: markItemInspected(request, "LIGHT-001")
        DS->>RR: додати ReturnInspection(HEALTHY)
        RM->>ES: completeReturn(request)
        ES->>RR: AWAITING_INSPECTION -> COMPLETED
        ES-->>M: повернення підтверджено
    end

    App->>StaticHtmlGenerator: generate()
    StaticHtmlGenerator->>PositionStorageService: readPositions()
    PositionStorageService->>SQLitePositionStorageService: readPositions()
    SQLitePositionStorageService->>Connection: SELECT ... ORDER BY rental_request_id, equipment_code
    Connection-->>SQLitePositionStorageService: збережені рядки
    SQLitePositionStorageService-->>PositionStorageService: RequestPositionRow[]
    PositionStorageService-->>StaticHtmlGenerator: RequestPositionRow[]
    StaticHtmlGenerator->>StaticHtmlGenerator: сформувати повний HTML і екранувати клітинки
    StaticHtmlGenerator-->>App: target/eventrental.html створено
    App-->>Main: сценарій завершено
    Main->>Connection: close() у finally
    alt з'єднання закрито успішно
        Main->>Main: УСПІХ: Дані збережено у target/eventrental.db
        Main->>Main: УСПІХ: Вебсторінку створено: target/eventrental.html
    else помилка закриття
        Main->>Main: ВІДМОВА: Не вдалося закрити SQLite-з'єднання
        Note over Main: фінальні рядки успіху не друкуються, код завершення ненульовий
    end
```
