# UML: діаграма класів

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[]) void
        ~closeConnection(Connection, boolean, int) int
        ~reportDatabaseOpenFailure(ProvisionException) int
        ~reportFailure(String) int
    }
    class DemoData {
        +initialize(InMemoryRentalRepository) void
    }
    class DemoApplication {
        -InMemoryRentalRepository repository
        -AvailabilityService availabilityService
        -EquipmentSetService equipmentSetService
        -DamageService damageService
        -InstallationService installationService
        -RentalRequestService rentalRequestService
        -RentalRequestFactory rentalRequestFactory
        -PositionStorageService positionStorageService
        -StaticHtmlGenerator htmlGenerator
        -Organizer organizer
        -RentalManager rentalManager
        -Installer installer
        +DemoApplication(InMemoryRentalRepository, RentalRequestFactory, PositionStorageService, StaticHtmlGenerator)
        +run() boolean
        -printOperation(OperationResult) void
    }
    class ConsoleApplication {
        -InMemoryRentalRepository repository
        -ConsoleInput input
        -RentalRequestFactory requestFactory
        -PositionStorageService positionStorageService
        +ConsoleApplication(InMemoryRentalRepository, RentalRequestFactory, PositionStorageService)
        +run() void
        -organizerMenu(Organizer, RentalRequestService) void
        -addPositionsLoop(Organizer, RentalRequest) void
        -printPositionOperation(OperationResult) void
        -managerMenu(RentalManager, DamageService, RentalRequestService) void
        -installerMenu(Installer, RentalRequestService) void
        -readRequest(RentalRequestService) RentalRequest
    }
    class ConsoleInput {
        -Scanner scanner
        +ConsoleInput(Scanner)
        +readLine(String) String
        +readInt(String) int
    }

    class RentalParticipant {
        <<abstract>>
        -String id
        -String name
        #RentalParticipant(String, String)
        +getId() String
        +getName() String
        +getRoleName()* String
        +getParticipantDescription(boolean) String
        +getParticipantDescription() String
    }
    class Organizer {
        -RentalRequestService rentalRequestService
        -AvailabilityService availabilityService
        +Organizer(String, String, RentalRequestService, AvailabilityService)
        +createRequest(Event) OperationResult
        +addPosition(RentalRequest, String, int) OperationResult
        +checkAvailability(RentalRequest) Map~String,Integer~
        +getRoleName() String
    }
    class RentalManager {
        -AvailabilityService availabilityService
        -EquipmentSetService equipmentSetService
        -DamageService damageService
        +RentalManager(String, String, AvailabilityService, EquipmentSetService, DamageService)
        +checkAvailability(RentalRequest) Map~String,Integer~
        +formEquipmentSet(RentalRequest) OperationResult
        +reportDamage(RentalRequest, String, String) OperationResult
        +completeReturn(RentalRequest) OperationResult
        +completeReturnWithInspection(RentalRequest, String) OperationResult
        +getRoleName() String
    }
    class Installer {
        -InstallationService installationService
        -AvailabilityService availabilityService
        +Installer(String, String, InstallationService, AvailabilityService)
        +startInstallation(RentalRequest) OperationResult
        +completeInstallation(RentalRequest) OperationResult
        +startDismantling(RentalRequest) OperationResult
        +checkAvailability(RentalRequest) Map~String,Integer~
        +getRoleName() String
    }

    class RentalRequest {
        -UUID id
        -Event event
        -String organizerName
        -List~RequestPosition~ positions
        -List~DamageReport~ damageReports
        -List~ReturnInspection~ returnInspections
        -EquipmentSet equipmentSet
        -RentalRequestStatus status
        -RentalRequestState state
        -PositionStorageService positionStorageService
        +RentalRequest(Event, PositionStorageService) @Inject
        +getId() UUID
        +getEvent() Event
        +getOrganizerName() String
        +setOrganizerName(String) void
        +getPositions() List~RequestPosition~
        +getDamageReports() List~DamageReport~
        +getReturnInspections() List~ReturnInspection~
        +getEquipmentSet() EquipmentSet
        +getStatus() RentalRequestStatus
        +getState() RentalRequestState
        +addPosition(RequestPosition) void
        +setEquipmentSet(EquipmentSet) void
        +setStatus(RentalRequestStatus) void
        +setState(RentalRequestState) void
        +addDamageReport(DamageReport) void
        +addReturnInspection(ReturnInspection) void
        +reserveItems(WarehouseService) void
    }
    class Event {
        -String name
        -String location
        -LocalDate eventDate
        +Event(String, String, LocalDate)
        +getName() String
        +getLocation() String
        +getEventDate() LocalDate
        +equals(Object) boolean
        +hashCode() int
    }
    class RequestItem {
        -Equipment equipment
        -int requestedQuantity
        -AvailabilityStatus availabilityStatus
        +RequestItem(Equipment, int)
        +RequestItem(Equipment)
        +getEquipment() Equipment
        +getRequestedQuantity() int
        +getAvailabilityStatus() AvailabilityStatus
        +setAvailabilityStatus(AvailabilityStatus) void
    }
    class RequestPosition {
        +RequestPosition(Equipment, int)
    }
    class Equipment {
        -String id
        -String name
        -String category
        -List~EquipmentItem~ items
        +Equipment(String, String, String)
        +getId() String
        +getName() String
        +getCategory() String
        +getItems() List~EquipmentItem~
        +addItem(EquipmentItem) void
    }
    class EquipmentItem {
        -String itemId
        -EquipmentItemStatus status
        -Equipment equipment
        -DamageReport damageReport
        -UUID assignedRequestId
        +EquipmentItem(String)
        +getItemId() String
        +getStatus() EquipmentItemStatus
        +getEquipment() Equipment
        +getDamageReport() DamageReport
        +getAssignedRequestId() UUID
        +setStatus(EquipmentItemStatus) void
        +setEquipment(Equipment) void
        +setDamageReport(DamageReport) void
        +setAssignedRequestId(UUID) void
    }
    class EquipmentSet {
        -UUID id
        -RentalRequest request
        -List~EquipmentItem~ items
        -boolean inspectionCompleted
        -Set~String~ inspectedItemIds
        -Map~String,ReturnInspection~ returnInspections
        +EquipmentSet(RentalRequest)
        +getId() UUID
        +getRequest() RentalRequest
        +getItems() List~EquipmentItem~
        +isInspectionCompleted() boolean
        +setInspectionCompleted(boolean) void
        +addItem(EquipmentItem) void
        +markItemInspected(EquipmentItem) void
        +addReturnInspection(ReturnInspection) void
        +getReturnInspections() List~ReturnInspection~
        +isAllItemsInspected() boolean
    }
    class DamageReport {
        -UUID id
        -RentalRequest request
        -EquipmentItem item
        -String description
        -LocalDateTime reportedAt
        +DamageReport(RentalRequest, EquipmentItem, String)
        +getId() UUID
        +getRequest() RentalRequest
        +getItem() EquipmentItem
        +getDescription() String
        +getReportedAt() LocalDateTime
    }
    class ReturnInspection {
        -UUID id
        -String equipmentItemId
        -Result result
        -DamageReport damageReport
        +ReturnInspection(String, Result, DamageReport)
        +getId() UUID
        +getEquipmentItemId() String
        +getResult() Result
        +getDamageReport() DamageReport
    }
    class Result {
        <<enumeration>>
        HEALTHY
        DAMAGED
    }
    class RentalRequestStatus {
        <<enumeration>>
        NEW
        EQUIPMENT_SET_READY
        INSTALLATION_IN_PROGRESS
        AWAITING_INSPECTION
        COMPLETED
    }
    class EquipmentItemStatus {
        <<enumeration>>
        AVAILABLE
        RESERVED
        IN_USE
        DAMAGED
    }
    class AvailabilityStatus {
        <<enumeration>>
        AVAILABLE
        PARTIALLY_AVAILABLE
        UNAVAILABLE
    }

    class IEquipmentAvailability {
        <<interface>>
        +checkAvailability(RentalRequest) Map~String,Integer~
    }
    class AvailabilityService {
        <<interface>>
        +checkAvailability(RentalRequest) Map~String,Integer~
    }
    class InMemoryAvailabilityService {
        -RentalRequestRepository requestRepository
        +InMemoryAvailabilityService(RentalRequestRepository)
        +checkAvailability(RentalRequest) Map~String,Integer~
    }
    class WarehouseService {
        <<interface>>
        +getAvailableQuantity(String) int
        +reserve(EquipmentItem) boolean
        +release(EquipmentItem) void
    }
    class OperationResult {
        -boolean success
        -String message
        -OperationResult(boolean, String)
        +success(String) OperationResult
        +failure(String) OperationResult
        +isSuccess() boolean
        +getMessage() String
    }
    class RentalRequestService {
        -RentalRequestRepository requestRepository
        -EquipmentRepository equipmentRepository
        -RentalRequestFactory rentalRequestFactory
        +RentalRequestService(RentalRequestRepository, EquipmentRepository, RentalRequestFactory)
        +createRequest(Event) OperationResult
        +findById(UUID) Optional~RentalRequest~
        +addPosition(RentalRequest, String, int) OperationResult
    }
    class EquipmentSetService {
        -EquipmentRepository equipmentRepository
        -RentalRequestRepository requestRepository
        -AvailabilityService availabilityService
        +EquipmentSetService(EquipmentRepository, RentalRequestRepository, AvailabilityService)
        +formSet(RentalRequest) OperationResult
        +completeReturn(RentalRequest) OperationResult
    }
    class InstallationService {
        +startInstallation(RentalRequest) OperationResult
        +completeInstallation(RentalRequest) OperationResult
        +startDismantling(RentalRequest) OperationResult
    }
    class DamageService {
        -EquipmentRepository equipmentRepository
        +DamageService(EquipmentRepository)
        +reportDamage(RentalRequest, String, String) OperationResult
        +markItemInspected(RentalRequest, String) OperationResult
    }
    class RentalRequestRepository {
        <<interface>>
        +save(RentalRequest) RentalRequest
        +findById(UUID) Optional~RentalRequest~
        +findAll() List~RentalRequest~
    }
    class EquipmentRepository {
        <<interface>>
        +findEquipmentById(String) Optional~Equipment~
        +findItemById(String) Optional~EquipmentItem~
        +findAllEquipment() List~Equipment~
    }
    class InMemoryRentalRepository {
        -Map~UUID,RentalRequest~ requests
        -Map~String,Equipment~ equipmentById
        +addEquipment(Equipment) void
        +save(RentalRequest) RentalRequest
        +findById(UUID) Optional~RentalRequest~
        +findAll() List~RentalRequest~
        +findEquipmentById(String) Optional~Equipment~
        +findItemById(String) Optional~EquipmentItem~
        +findAllEquipment() List~Equipment~
    }
    class RentalRequestState {
        <<interface>>
        +canFormEquipmentSet() boolean
        +canStartInstallation() boolean
        +canCompleteInstallation() boolean
        +canStartDismantling() boolean
        +canReportDamage() boolean
        +canCompleteReturn() boolean
        +formEquipmentSet(RentalRequest) void
        +startInstallation(RentalRequest) void
        +completeInstallation(RentalRequest) void
        +startDismantling(RentalRequest) void
        +completeReturn(RentalRequest) void
    }
    class NewState {
        +canFormEquipmentSet() boolean
        +canStartInstallation() boolean
        +canCompleteInstallation() boolean
        +canStartDismantling() boolean
        +canReportDamage() boolean
        +canCompleteReturn() boolean
        +formEquipmentSet(RentalRequest) void
        +startInstallation(RentalRequest) void
        +completeInstallation(RentalRequest) void
        +startDismantling(RentalRequest) void
        +completeReturn(RentalRequest) void
    }
    class EquipmentSetReadyState {
        +canFormEquipmentSet() boolean
        +canStartInstallation() boolean
        +canCompleteInstallation() boolean
        +canStartDismantling() boolean
        +canReportDamage() boolean
        +canCompleteReturn() boolean
        +formEquipmentSet(RentalRequest) void
        +startInstallation(RentalRequest) void
        +completeInstallation(RentalRequest) void
        +startDismantling(RentalRequest) void
        +completeReturn(RentalRequest) void
    }
    class InstallationState {
        -boolean installationCompleted
        +canFormEquipmentSet() boolean
        +canStartInstallation() boolean
        +canCompleteInstallation() boolean
        +canStartDismantling() boolean
        +canReportDamage() boolean
        +canCompleteReturn() boolean
        +formEquipmentSet(RentalRequest) void
        +startInstallation(RentalRequest) void
        +completeInstallation(RentalRequest) void
        +startDismantling(RentalRequest) void
        +completeReturn(RentalRequest) void
    }
    class AwaitingInspectionState {
        +canFormEquipmentSet() boolean
        +canStartInstallation() boolean
        +canCompleteInstallation() boolean
        +canStartDismantling() boolean
        +canReportDamage() boolean
        +canCompleteReturn() boolean
        +formEquipmentSet(RentalRequest) void
        +startInstallation(RentalRequest) void
        +completeInstallation(RentalRequest) void
        +startDismantling(RentalRequest) void
        +completeReturn(RentalRequest) void
    }
    class CompletedState {
        +canFormEquipmentSet() boolean
        +canStartInstallation() boolean
        +canCompleteInstallation() boolean
        +canStartDismantling() boolean
        +canReportDamage() boolean
        +canCompleteReturn() boolean
        +formEquipmentSet(RentalRequest) void
        +startInstallation(RentalRequest) void
        +completeInstallation(RentalRequest) void
        +startDismantling(RentalRequest) void
        +completeReturn(RentalRequest) void
    }

    Main ..> DemoData : initialize
    Main ..> DemoApplication : run
    DemoApplication --> InMemoryRentalRepository
    DemoApplication --> Organizer
    DemoApplication --> RentalManager
    DemoApplication --> Installer
    DemoApplication --> AvailabilityService
    DemoApplication --> EquipmentSetService
    DemoApplication --> DamageService
    DemoApplication --> InstallationService
    DemoApplication --> RentalRequestService
    ConsoleApplication --> ConsoleInput
    ConsoleApplication --> Organizer
    ConsoleApplication --> RentalManager
    ConsoleApplication --> Installer

    RentalParticipant <|-- Organizer
    RentalParticipant <|-- RentalManager
    RentalParticipant <|-- Installer
    IEquipmentAvailability <|.. Organizer
    IEquipmentAvailability <|.. RentalManager
    IEquipmentAvailability <|.. Installer
    AvailabilityService --|> IEquipmentAvailability
    AvailabilityService <|.. InMemoryAvailabilityService

    RentalRequest "1" --> "1" Event
    RentalRequest "1" *-- "*" RequestPosition
    RequestPosition --|> RequestItem
    RequestItem --> Equipment
    RequestItem --> AvailabilityStatus
    RentalRequest "1" o-- "0..1" EquipmentSet
    RentalRequest "1" o-- "*" DamageReport
    RentalRequest "1" o-- "*" ReturnInspection
    RentalRequest --> RentalRequestStatus
    RentalRequest --> RentalRequestState
    Equipment "1" *-- "*" EquipmentItem
    EquipmentItem --> EquipmentItemStatus
    EquipmentItem --> DamageReport
    EquipmentSet "1" *-- "*" EquipmentItem
    EquipmentSet "1" *-- "*" ReturnInspection
    EquipmentSet --> RentalRequest
    ReturnInspection --> Result
    ReturnInspection --> DamageReport
    DamageReport --> RentalRequest
    DamageReport --> EquipmentItem

    RentalRequestRepository <|.. InMemoryRentalRepository
    EquipmentRepository <|.. InMemoryRentalRepository
    RentalRequestState <|.. NewState
    RentalRequestState <|.. EquipmentSetReadyState
    RentalRequestState <|.. InstallationState
    RentalRequestState <|.. AwaitingInspectionState
    RentalRequestState <|.. CompletedState

    Organizer ..> RentalRequestService
    Organizer ..> AvailabilityService
    RentalManager ..> AvailabilityService
    RentalManager ..> EquipmentSetService : formEquipmentSet calls formSet
    RentalManager ..> DamageService
    Installer ..> InstallationService
    InMemoryAvailabilityService ..> RentalRequestRepository
    RentalRequestService ..> RentalRequestRepository
    RentalRequestService ..> EquipmentRepository
    EquipmentSetService ..> EquipmentRepository
    EquipmentSetService ..> RentalRequestRepository
    EquipmentSetService ..> AvailabilityService
    DamageService ..> EquipmentRepository
    RentalRequest ..> WarehouseService : reserveItems
    DemoData ..> Equipment
    DemoData ..> EquipmentItem

    class EventRentalModule {
        <<AbstractModule>>
        #configure() void
        ~provideConnection() Connection
    }
    class GuiceRentalRequestFactory {
        -Injector rootInjector
        +GuiceRentalRequestFactory(Injector)
        +create(Event) RentalRequest
    }
    class RentalRequestFactory {
        <<interface>>
        +create(Event) RentalRequest
    }
    class PositionStorageService {
        <<interface>>
        +prepareCurrentDataSet() void
        +savePosition(RentalRequest, RequestPosition) void
        +readPositions() List~RequestPositionRow~
    }
    class SQLitePositionStorageService {
        -Connection connection
        +prepareCurrentDataSet() void
        +savePosition(RentalRequest, RequestPosition) void
        +readPositions() List~RequestPositionRow~
    }
    class RequestPositionRow {
        <<record>>
        +RequestPositionRow(String, String, String, int, String)
        +rentalRequestId() String
        +equipmentCode() String
        +equipmentName() String
        +requestedQuantity() int
        +availabilityStatus() String
    }
    class StaticHtmlGenerator {
        -PositionStorageService storage
        +StaticHtmlGenerator(PositionStorageService)
        +generate() void
    }
    class PositionStorageException {
        +PositionStorageException(String, Throwable)
    }
    class AbstractModule {
        <<abstract>>
        #configure() void
    }
    class Injector {
        <<interface>>
        +createChildInjector(Module...) Injector
        +getInstance(Class) Object
    }
    class Connection {
        <<interface>>
        +close() void
    }

    EventRentalModule --|> AbstractModule
    EventRentalModule --> PositionStorageService : bind
    EventRentalModule --> SQLitePositionStorageService : singleton
    EventRentalModule ..> Connection : @Provides singleton
    PositionStorageService <|.. SQLitePositionStorageService
    RentalRequestFactory <|.. GuiceRentalRequestFactory
    GuiceRentalRequestFactory ..> RentalRequest : createChildInjector/getInstance
    GuiceRentalRequestFactory --> Injector
    Injector ..> RentalRequest
    RentalRequest --> PositionStorageService : @Inject
    RentalRequestService --> RentalRequestFactory
    StaticHtmlGenerator --> PositionStorageService
    SQLitePositionStorageService ..> PositionStorageException
    Main ..> Injector : Guice.createInjector
    Main ..> EventRentalModule
    Main ..> GuiceRentalRequestFactory : new
    Main ..> Connection : close in finally
```
