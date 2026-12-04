# UML: діаграма послідовностей

## Створення заявки та формування комплекту

```mermaid
sequenceDiagram
    participant O as Organizer
    participant RS as RentalRequestService
    participant R as RentalRequest
    participant RM as RentalManager
    participant AS as IEquipmentAvailability
    participant ES as EquipmentSetService

    O->>RS: createRequest(Event)
    RS->>R: new RentalRequest(Event)
    RS-->>O: OperationResult requestId
    O->>RS: addPosition(request, equipmentId, quantity)
    RM->>AS: checkAvailability(request)
    AS-->>RM: доступна кількість
    RM->>ES: formSet(request)
    ES-->>RM: комплект і статус EQUIPMENT_SET_READY
```

## Монтаж, демонтаж і пошкодження

```mermaid
sequenceDiagram
    participant I as Installer
    participant IS as InstallationService
    participant R as RentalRequest
    participant RM as RentalManager
    participant DS as DamageService

    I->>IS: startInstallation(request)
    IS->>R: EQUIPMENT_SET_READY -> INSTALLATION_IN_PROGRESS
    I->>IS: completeInstallation(request)
    I->>IS: startDismantling(request)
    IS->>R: INSTALLATION_IN_PROGRESS -> AWAITING_INSPECTION
    RM->>DS: reportDamage(request, itemId, description)
    DS-->>RM: DamageReport та стан DAMAGED
    RM->>DS: markItemInspected(request, itemId)
```
