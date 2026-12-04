# UML: діаграма класів

```mermaid
classDiagram
    RentalParticipant <|-- Organizer
    RentalParticipant <|-- RentalManager
    RentalParticipant <|-- Installer

    IEquipmentAvailability <|.. Organizer
    IEquipmentAvailability <|.. RentalManager
    IEquipmentAvailability <|.. Installer
    IEquipmentAvailability <|.. InMemoryAvailabilityService

    RentalRequest "1" --> "1" Event
    RentalRequest "1" *-- "*" RequestPosition
    RentalRequest "1" o-- "0..1" EquipmentSet
    RentalRequest "1" o-- "*" DamageReport
    RequestPosition --> Equipment
    Equipment "1" *-- "*" EquipmentItem
    EquipmentSet "1" *-- "*" EquipmentItem
    RentalRequest ..> WarehouseService : reserveItems(WarehouseService)

    RentalRequestRepository <|.. InMemoryRentalRepository
    EquipmentRepository <|.. InMemoryRentalRepository
    RentalRequestState <|.. NewState
    RentalRequestState <|.. EquipmentSetReadyState
    RentalRequestState <|.. InstallationState
    RentalRequestState <|.. AwaitingInspectionState
    RentalRequestState <|.. CompletedState
    AvailabilityService --|> IEquipmentAvailability

    Organizer ..> RentalRequestService
    RentalManager ..> AvailabilityService
    RentalManager ..> EquipmentSetService
    RentalManager ..> DamageService
    Installer ..> InstallationService

    class RentalParticipant {<<abstract>> -String id -String name +getRoleName()* String}
    class IEquipmentAvailability {<<interface>> +checkAvailability(RentalRequest) Map~String,Integer~}
    class WarehouseService {<<interface>> +getAvailableQuantity(String) int +reserve(EquipmentItem) boolean +release(EquipmentItem) void}
    class Organizer {+Organizer(String,String,RentalRequestService) +createRequest(Event) OperationResult +addPosition(RentalRequest,String,int) OperationResult +getRoleName() String}
    class RentalManager {+RentalManager(String,String,AvailabilityService,EquipmentSetService,DamageService) +checkAvailability(RentalRequest) Map~String,Integer~ +getRoleName() String}
    class Installer {+Installer(String,String,InstallationService) +startInstallation(RentalRequest) OperationResult +getRoleName() String}

    class RentalRequest {+RentalRequest(Event) +addPosition(RequestPosition) void +addPosition(RequestPosition,AvailabilityStatus) void +reserveItems(WarehouseService) void}
    class RequestPosition {+RequestPosition(Equipment,int) +RequestPosition(Equipment,int,AvailabilityStatus)}
    class Equipment {+Equipment(String,String,String) +addItem(EquipmentItem) void}
    class EquipmentItem {+EquipmentItem(String,EquipmentItemStatus) +setStatus(EquipmentItemStatus) void}
    class EquipmentSet {+EquipmentSet(RentalRequest) +addItem(EquipmentItem) void +isAllItemsInspected() boolean}
    class Event {+Event(String,String,LocalDate)}
    class DamageReport {+DamageReport(UUID,RentalRequest,EquipmentItem,String)}
```
