# UML: діаграма класів

```mermaid
classDiagram
    Actor <|-- Organizer
    Actor <|-- RentalManager
    Actor <|-- Installer

    RentalRequest "1" *-- "*" RequestPosition
    RentalRequest "1" o-- "0..1" EquipmentSet
    RentalRequest "1" o-- "*" DamageReport
    RentalRequest --> RentalRequestStatus
    RentalRequest --> RentalRequestState

    Equipment "1" *-- "*" EquipmentItem
    EquipmentSet "1" *-- "*" EquipmentItem
    EquipmentItem --> EquipmentItemStatus
    DamageReport --> EquipmentItem

    RentalRequestRepository <|.. InMemoryRentalRepository
    EquipmentRepository <|.. InMemoryRentalRepository
    AvailabilityService <|.. InMemoryAvailabilityService

    RentalRequestState <|.. NewState
    RentalRequestState <|.. EquipmentSetReadyState
    RentalRequestState <|.. InstallationState
    RentalRequestState <|.. AwaitingInspectionState
    RentalRequestState <|.. CompletedState

    Organizer --> RentalRequestService
    RentalManager --> AvailabilityService
    RentalManager --> EquipmentSetService
    RentalManager --> DamageService
    Installer --> InstallationService

    RentalRequestService --> RentalRequestRepository
    EquipmentSetService --> EquipmentRepository
    DamageService --> EquipmentRepository

    class Actor {<<abstract>> +String id +String name +getRoleName()}
    class RentalRequest {+UUID id +getStatus() +addPosition()}
    class EquipmentSet {+UUID id +addItem() +isAllItemsInspected()}
    class RentalRequestState {<<interface>> +canFormEquipmentSet() +canStartInstallation()}
    class RentalRequestRepository {<<interface>> +save() +findById() +findAll()}
    class EquipmentRepository {<<interface>> +findEquipmentById() +findItemById()}
```
