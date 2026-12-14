# UML: діаграма класів

```mermaid
classDiagram
    direction TB

namespace model {
    class AvailabilityStatus {
        <<enumeration>>
        AVAILABLE
        PARTIALLY_AVAILABLE
        UNAVAILABLE
    }
    class DamageReport {
        - UUID id
        - RentalRequest request
        - EquipmentItem item
        - String description
        - LocalDateTime reportedAt
        + getId() UUID
        + getRequest() RentalRequest
        + getItem() EquipmentItem
        + getDescription() String
        + getReportedAt() LocalDateTime
        + DamageReport(RentalRequest,EquipmentItem,String)
    }
    class Equipment {
        - String id
        - String name
        - String category
        - List~EquipmentItem~ items
        + getId() String
        + getName() String
        + getCategory() String
        + getItems() List~EquipmentItem~
        + addItem(EquipmentItem) void
        + Equipment(String,String,String)
    }
    class EquipmentItem {
        - String itemId
        - EquipmentItemStatus status
        - Equipment equipment
        - DamageReport damageReport
        - UUID assignedRequestId
        + getItemId() String
        + getStatus() EquipmentItemStatus
        + getEquipment() Equipment
        + getDamageReport() DamageReport
        + getAssignedRequestId() UUID
        + setStatus(EquipmentItemStatus) void
        + setEquipment(Equipment) void
        + setDamageReport(DamageReport) void
        + setAssignedRequestId(UUID) void
        + EquipmentItem(String)
    }
    class EquipmentItemStatus {
        <<enumeration>>
        AVAILABLE
        RESERVED
        IN_USE
        DAMAGED
    }
    class EquipmentSet {
        - UUID id
        - RentalRequest request
        - List~EquipmentItem~ items
        - boolean inspectionCompleted
        - Set~String~ inspectedItemIds
        - java.util.Map~String,ReturnInspection~ returnInspections
        + getId() UUID
        + getRequest() RentalRequest
        + getItems() List~EquipmentItem~
        + isInspectionCompleted() boolean
        + setInspectionCompleted(boolean) void
        + addItem(EquipmentItem) void
        + markItemInspected(EquipmentItem) void
        + addReturnInspection(ReturnInspection) void
        + getReturnInspections() java.util.List~ReturnInspection~
        + isAllItemsInspected() boolean
        + EquipmentSet(RentalRequest)
    }
    class Event {
        - String name
        - String location
        - LocalDate eventDate
        + getName() String
        + getLocation() String
        + getEventDate() LocalDate
        + equals(Object) boolean
        + hashCode() int
        + Event(String,String,LocalDate)
    }
    class RentalParticipant {
        - String id
        - String name
        + getId() String
        + getName() String
        + getRoleName() String
        + getParticipantDescription(boolean) String
        + getParticipantDescription() String
        # RentalParticipant(String,String)
    }
    class RentalRequest {
        - UUID id
        - Event event
        - String organizerName
        - List~RequestPosition~ positions
        - List~DamageReport~ damageReports
        - List~ReturnInspection~ returnInspections
        - EquipmentSet equipmentSet
        - RentalRequestStatus status
        - RentalRequestState state
        - PositionStorageService positionStorageService
        + getId() UUID
        + getEvent() Event
        + getOrganizerName() String
        + setOrganizerName(String) void
        + getPositions() List~RequestPosition~
        + getDamageReports() List~DamageReport~
        + getReturnInspections() List~ReturnInspection~
        + getEquipmentSet() EquipmentSet
        + getStatus() RentalRequestStatus
        + getState() RentalRequestState
        + addPosition(RequestPosition) void
        + readPositions() RentalRequestResult
        + addRequestPosition(RequestPosition) RentalRequestResult
        + updateRequestPosition(String,RequestPosition) RentalRequestResult
        + removeRequestPosition(String) RentalRequestResult
        - positionExists(String) boolean
        - requiredText(Object) String
        - validQuantity(Object) Integer
        - validAvailability(Object) AvailabilityStatus
        - validPosition(String,String,int,AvailabilityStatus) RequestPosition
        - validationFailure(String) RentalRequestResult
        + setEquipmentSet(EquipmentSet) void
        + setStatus(RentalRequestStatus) void
        + setState(RentalRequestState) void
        + addDamageReport(DamageReport) void
        + addReturnInspection(ReturnInspection) void
        + reserveItems(com.eventrental.service.WarehouseService) void
        + RentalRequest(Event,PositionStorageService)
    }
    class RentalRequestResult {
        - Kind kind
        - String message
        - List~RequestPosition~ positions
        + readSuccess(List~RequestPosition~) RentalRequestResult
        + validationFailure(String) RentalRequestResult
        + positionNotFound(String) RentalRequestResult
        + getKind() Kind
        + getMessage() String
        + getPositions() List~RequestPosition~
        - RentalRequestResult(Kind,String,List~RequestPosition~)
    }
    class Kind {
        <<enumeration>>
        READ_SUCCESS
        POSITION_ADDED
        POSITION_UPDATED
        POSITION_DELETED
        VALIDATION_FAILURE
        NOT_FOUND
        STATE_CHANGE_FORBIDDEN
        STORAGE_FAILURE
    }
    class RentalRequestStatus {
        <<enumeration>>
        NEW
        EQUIPMENT_SET_READY
        INSTALLATION_IN_PROGRESS
        AWAITING_INSPECTION
        COMPLETED
    }
    class RequestItem {
        - Equipment equipment
        - int requestedQuantity
        - AvailabilityStatus availabilityStatus
        + getEquipment() Equipment
        + getRequestedQuantity() int
        + getAvailabilityStatus() AvailabilityStatus
        + setAvailabilityStatus(AvailabilityStatus) void
        + RequestItem(Equipment,int)
        + RequestItem(Equipment)
    }
    class RequestPosition {
        - Object requestEquipmentCode
        - Object requestEquipmentName
        - Object requestQuantity
        - Object requestAvailabilityStatus
        - boolean containsRequestCode
        + fromRequestValues(Object,Object,Object,Object) RequestPosition
        + fromRequestValues(Object,Object,Object,Object,boolean) RequestPosition
        + getRequestEquipmentCode() Object
        + getRequestEquipmentName() Object
        + getRequestQuantity() Object
        + getRequestAvailabilityStatus() Object
        + containsRequestCode() boolean
        + RequestPosition(Equipment,int)
        + RequestPosition(Equipment)
        - RequestPosition(Object,Object,Object,Object,boolean)
    }
    class ReturnInspection {
        - UUID id
        - String equipmentItemId
        - Result result
        - DamageReport damageReport
        + getId() UUID
        + getEquipmentItemId() String
        + getResult() Result
        + getDamageReport() DamageReport
        + ReturnInspection(String,Result,DamageReport)
    }
    class Result {
        <<enumeration>>
        HEALTHY
        DAMAGED
    }
    class EquipmentRepository {
        <<interface>>
        + findEquipmentById(String) Optional~Equipment~
        + findItemById(String) Optional~EquipmentItem~
        + findAllEquipment() List~Equipment~
    }
    class InMemoryRentalRepository {
        - Map~UUID,RentalRequest~ requests
        - Map~String,Equipment~ equipmentById
        + addEquipment(Equipment) void
        + save(RentalRequest) RentalRequest
        + findById(UUID) Optional~RentalRequest~
        + findAll() List~RentalRequest~
        + findEquipmentById(String) Optional~Equipment~
        + findItemById(String) Optional~EquipmentItem~
        + findAllEquipment() List~Equipment~
    }
    class RentalRequestRepository {
        <<interface>>
        + save(RentalRequest) RentalRequest
        + findById(UUID) Optional~RentalRequest~
        + findAll() List~RentalRequest~
    }
    class Installer {
        - InstallationService installationService
        - AvailabilityService availabilityService
        + startInstallation(RentalRequest) OperationResult
        + completeInstallation(RentalRequest) OperationResult
        + startDismantling(RentalRequest) OperationResult
        + checkAvailability(RentalRequest) java.util.Map~String,Integer~
        + getRoleName() String
        + Installer(String,String,InstallationService,AvailabilityService)
    }
    class Organizer {
        - RentalRequestService rentalRequestService
        - AvailabilityService availabilityService
        + createRequest(Event) OperationResult
        + addPosition(RentalRequest,String,int) OperationResult
        + checkAvailability(RentalRequest) java.util.Map~String,Integer~
        + getRoleName() String
        + Organizer(String,String,RentalRequestService,AvailabilityService)
    }
    class RentalManager {
        - AvailabilityService availabilityService
        - EquipmentSetService equipmentSetService
        - DamageService damageService
        + checkAvailability(RentalRequest) java.util.Map~String,Integer~
        + formEquipmentSet(RentalRequest) OperationResult
        + reportDamage(RentalRequest,String,String) OperationResult
        + completeReturn(RentalRequest) OperationResult
        + completeReturnWithInspection(RentalRequest,String) OperationResult
        + getRoleName() String
        + RentalManager(String,String,AvailabilityService,EquipmentSetService,DamageService)
    }
    class AvailabilityService {
        <<interface>>
        + checkAvailability(RentalRequest) Map~String,Integer~
    }
    class DamageService {
        - EquipmentRepository equipmentRepository
        + reportDamage(RentalRequest,String,String) OperationResult
        + markItemInspected(RentalRequest,String) OperationResult
        + DamageService(EquipmentRepository)
    }
    class EquipmentSetService {
        - EquipmentRepository equipmentRepository
        - RentalRequestRepository requestRepository
        - AvailabilityService availabilityService
        + formSet(RentalRequest) OperationResult
        + completeReturn(RentalRequest) OperationResult
        + EquipmentSetService(EquipmentRepository,RentalRequestRepository,AvailabilityService)
    }
    class IEquipmentAvailability {
        <<interface>>
        + checkAvailability(RentalRequest) Map~String,Integer~
    }
    class InMemoryAvailabilityService {
        - RentalRequestRepository requestRepository
        + checkAvailability(RentalRequest) Map~String,Integer~
        + InMemoryAvailabilityService(RentalRequestRepository)
    }
    class InstallationService {
        + startInstallation(RentalRequest) OperationResult
        + completeInstallation(RentalRequest) OperationResult
        + startDismantling(RentalRequest) OperationResult
    }
    class OperationResult {
        - boolean success
        - String message
        + success(String) OperationResult
        + failure(String) OperationResult
        + isSuccess() boolean
        + getMessage() String
        - OperationResult(boolean,String)
    }
    class PositionStorageException {
        + PositionStorageException(String,Throwable)
    }
    class PositionStorageService {
        <<interface>>
        + prepareCurrentDataSet() void
        + savePosition(RentalRequest,RequestPosition) void
        + readPositions() List~RequestPositionRow~
        + updatePosition(String,RequestPosition) void
        + deletePosition(String) void
    }
    class RentalRequestFactory {
        <<interface>>
        + create(Event) RentalRequest
    }
    class RentalRequestService {
        - RentalRequestRepository requestRepository
        - EquipmentRepository equipmentRepository
        - RentalRequestFactory rentalRequestFactory
        + createRequest(Event) OperationResult
        + findById(UUID) Optional~RentalRequest~
        + addPosition(RentalRequest,String,int) OperationResult
        + RentalRequestService(RentalRequestRepository,EquipmentRepository,RentalRequestFactory)
    }
    class RequestPositionRow {
        <<record>>
        - String rentalRequestId
        - String equipmentCode
        - String equipmentName
        - int requestedQuantity
        - String availabilityStatus
        + rentalRequestId() String
        + equipmentCode() String
        + equipmentName() String
        + requestedQuantity() int
        + availabilityStatus() String
        + RequestPositionRow(String,String,String,int,String)
    }
    class WarehouseService {
        <<interface>>
        + getAvailableQuantity(String) int
        + reserve(EquipmentItem) boolean
        + release(EquipmentItem) void
    }
    class AwaitingInspectionState {
        + canFormEquipmentSet() boolean
        + canStartInstallation() boolean
        + canCompleteInstallation() boolean
        + canStartDismantling() boolean
        + canReportDamage() boolean
        + canCompleteReturn() boolean
        + formEquipmentSet(RentalRequest) void
        + startInstallation(RentalRequest) void
        + completeInstallation(RentalRequest) void
        + startDismantling(RentalRequest) void
        + completeReturn(RentalRequest) void
    }
    class CompletedState {
        + canFormEquipmentSet() boolean
        + canStartInstallation() boolean
        + canCompleteInstallation() boolean
        + canStartDismantling() boolean
        + canReportDamage() boolean
        + canCompleteReturn() boolean
        + formEquipmentSet(RentalRequest) void
        + startInstallation(RentalRequest) void
        + completeInstallation(RentalRequest) void
        + startDismantling(RentalRequest) void
        + completeReturn(RentalRequest) void
    }
    class EquipmentSetReadyState {
        + canFormEquipmentSet() boolean
        + canStartInstallation() boolean
        + canCompleteInstallation() boolean
        + canStartDismantling() boolean
        + canReportDamage() boolean
        + canCompleteReturn() boolean
        + formEquipmentSet(RentalRequest) void
        + startInstallation(RentalRequest) void
        + completeInstallation(RentalRequest) void
        + startDismantling(RentalRequest) void
        + completeReturn(RentalRequest) void
    }
    class InstallationState {
        - boolean installationCompleted
        + canFormEquipmentSet() boolean
        + canStartInstallation() boolean
        + canCompleteInstallation() boolean
        + canStartDismantling() boolean
        + canReportDamage() boolean
        + canCompleteReturn() boolean
        + formEquipmentSet(RentalRequest) void
        + startInstallation(RentalRequest) void
        + completeInstallation(RentalRequest) void
        + startDismantling(RentalRequest) void
        + completeReturn(RentalRequest) void
    }
    class NewState {
        + canFormEquipmentSet() boolean
        + canStartInstallation() boolean
        + canCompleteInstallation() boolean
        + canStartDismantling() boolean
        + canReportDamage() boolean
        + canCompleteReturn() boolean
        + formEquipmentSet(RentalRequest) void
        + startInstallation(RentalRequest) void
        + completeInstallation(RentalRequest) void
        + startDismantling(RentalRequest) void
        + completeReturn(RentalRequest) void
    }
    class RentalRequestState {
        <<interface>>
        + canFormEquipmentSet() boolean
        + canStartInstallation() boolean
        + canCompleteInstallation() boolean
        + canStartDismantling() boolean
        + canReportDamage() boolean
        + canCompleteReturn() boolean
        + formEquipmentSet(RentalRequest) void
        + startInstallation(RentalRequest) void
        + completeInstallation(RentalRequest) void
        + startDismantling(RentalRequest) void
        + completeReturn(RentalRequest) void
    }
}

namespace view {
    class EventRentalWebResponse {
        <<record>>
        - int statusCode
        - Map~String,Object~ data
        + statusCode() int
        + data() Map~String,Object~
        + getStatusCode() int
        + getData() Map~String,Object~
        + EventRentalWebResponse(int,Map~String,Object~)
    }
    class EventRentalWebView {
        + read(RentalRequestResult) EventRentalWebResponse
        + mutation(RentalRequestResult) EventRentalWebResponse
        + malformedRequest() EventRentalWebResponse
        + internalServerError() EventRentalWebResponse
        - positionData(RequestPosition) Map~String,Object~
        - message(int,String) EventRentalWebResponse
    }
    class WebPage {
        + renderPositions(List~RequestPosition~) void
        + showMessage(String, String) void
        + startEdit(RequestPosition) void
        + resetForm() void
        + deletePosition(String) void
    }
}

namespace controller {
    class EventRentalController {
        - RentalRequest rentalRequest
        - EventRentalWebView view
        + read() EventRentalWebResponse
        + create(Object,Object,Object,Object) EventRentalWebResponse
        + update(String,Object,boolean,Object,Object,Object) EventRentalWebResponse
        + delete(String) EventRentalWebResponse
        + malformedRequest() EventRentalWebResponse
        + internalServerError() EventRentalWebResponse
        + EventRentalController(RentalRequest,EventRentalWebView)
    }
}

namespace infrastructure {
    class EventRentalModule {
        # configure() void
        ~ provideConnection() Connection
    }
    class GuiceRentalRequestFactory {
        - Injector rootInjector
        + create(Event) RentalRequest
        # configure() void
        + GuiceRentalRequestFactory(Injector)
    }
    class Main {
        + main(String[]) void
        - ensureLoaded(RentalRequestResult) void
        - hasCause(Throwable,Class~? extends Throwable~) boolean
        - stopAndClose(EventRentalWebServer,Connection,AtomicBoolean) void
        ~ reportFailure(String) int
        ~ failureMessage(Throwable) String
    }
    class SQLitePositionStorageService {
        - Connection connection
        + prepareCurrentDataSet() void
        + savePosition(RentalRequest,RequestPosition) void
        + readPositions() List~RequestPositionRow~
        + updatePosition(String,RequestPosition) void
        + deletePosition(String) void
        + SQLitePositionStorageService(Connection)
    }
    class EventRentalWebServer {
        <<interface>>
        + start(EventRentalController,int) void
        + stop() void
    }
    class JavalinEventRentalWebServer {
        - ObjectMapper mapper
        - Javalin app
        - EventRentalController controller
        + start(EventRentalController,int) void
        + stop() void
        - handleMutation(Context,boolean) void
        - readObject(Context) JsonNode
        - value(JsonNode,String) Object
        - write(Context,EventRentalWebResponse) void
        + JavalinEventRentalWebServer()
    }
    class AbstractModule {
        # configure() void
    }
    class Injector {
        <<interface>>
        + createChildInjector(Module[]) Injector
        + getInstance(Class) Object
    }
    class Connection {
        <<interface>>
        + close() void
    }
}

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
    RentalRequest --> PositionStorageService
    RentalRequestResult ..> Kind
    RentalRequestResult ..> RequestPosition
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
    RentalManager ..> EquipmentSetService
    RentalManager ..> DamageService
    Installer ..> InstallationService
    InMemoryAvailabilityService ..> RentalRequestRepository
    RentalRequestService ..> RentalRequestRepository
    RentalRequestService ..> EquipmentRepository
    RentalRequestService ..> RentalRequestFactory
    EquipmentSetService ..> EquipmentRepository
    EquipmentSetService ..> RentalRequestRepository
    EquipmentSetService ..> AvailabilityService
    DamageService ..> EquipmentRepository
    RentalRequest ..> WarehouseService
    PositionStorageService <|.. SQLitePositionStorageService
    PositionStorageService --> RequestPositionRow
    SQLitePositionStorageService --> Connection
    SQLitePositionStorageService ..> PositionStorageException
    EventRentalController --> RentalRequest
    EventRentalController --> EventRentalWebView
    EventRentalWebView --> EventRentalWebResponse
    EventRentalWebView --> WebPage
    EventRentalWebServer <|.. JavalinEventRentalWebServer
    JavalinEventRentalWebServer --> EventRentalController
    EventRentalModule --|> AbstractModule
    EventRentalModule --> PositionStorageService
    EventRentalModule --> EventRentalWebServer
    EventRentalModule ..> Connection
    GuiceRentalRequestFactory --> Injector
    GuiceRentalRequestFactory ..> RentalRequest
    Main ..> Injector
    Main ..> EventRentalModule
    Main ..> GuiceRentalRequestFactory
    Main ..> EventRentalWebServer
    Main ..> Connection
```
