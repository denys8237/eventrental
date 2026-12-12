# UML: діаграма послідовностей

```mermaid
sequenceDiagram
    autonumber
    title UML-послідовність — демонстраційний цикл прокату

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

    rect rgb(235, 245, 255)
        Note over O,RR: 1. Заявка організатора
        O->>OS: createRequest(Event)
        OS->>RS: createRequest(Event)
        RS->>RR: new RentalRequest(Event)
        RS-->>OS: OperationResult.success
        OS-->>O: OperationResult
        O->>OS: addPosition(request, "LIGHT", 2)
        OS->>RS: addPosition(request, "LIGHT", 2)
        RS->>RR: addPosition(RequestPosition)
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
```
