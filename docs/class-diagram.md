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
        - id
        - request
        - item
        - description
        - reported_at
        + id() UUID
        + request()
        + item()
        + description() str
        + reported_at() datetime
        + DamageReport(request,item,str)
    }
    class Equipment {
        - id
        - name
        - category
        - items
        + id() str
        + name() str
        + category() str
        + items() tuple
        + Equipment(str,str,str)
        + add_item(item) None
    }
    class EquipmentItem {
        - item_id
        + status
        + equipment
        + damage_report
        + UUID assigned_request_id
        + item_id() str
        + EquipmentItem(str)
    }
    class EquipmentItemStatus {
        <<enumeration>>
        AVAILABLE
        RESERVED
        IN_USE
        DAMAGED
    }
    class EquipmentSet {
        - id
        - request
        - items
        + inspection_completed
        - set~str~ inspected_item_ids
        - dict~str,object~ return_inspections
        + id() UUID
        + request()
        + items() tuple
        + return_inspections() tuple
        + EquipmentSet(request)
        + add_item(item) None
        + mark_item_inspected(item) None
        + add_return_inspection(inspection) None
        + is_all_items_inspected() bool
    }
    class Event {
        - name
        - location
        - event_date
        + name() str
        + location() str
        + event_date() date
        + Event(str,str,date)
        + eq__(other) bool
        + hash__() int
    }
    class RentalParticipant {
        <<abstract>>
        - id
        - name
        + id() str
        + name() str
        + role_name() str
        + RentalParticipant(str,str)
        + get_participant_description(bool) str
    }
    class RentalRequest {
        - id
        - event
        - organizer_name
        - list~RequestPosition~ positions
        - list damage_reports
        - list return_inspections
        + equipment_set
        + status
        + state
        - position_storage_service
        - lock
        + id() UUID
        + event()
        + organizer_name() str
        + positions() tuple~RequestPosition~
        + damage_reports() tuple
        + return_inspections() tuple
        + RentalRequest(event,position_storage_service)
        + add_position(RequestPosition) None
        + read_positions() RentalRequestResult
        + add_request_position(RequestPosition) RentalRequestResult
        + update_request_position(str,RequestPosition) RentalRequestResult
        + remove_request_position(str) RentalRequestResult
        - position_exists(str) bool
        - required_text(Any) str$
        - valid_quantity(Any) int$
        - valid_availability(Any) AvailabilityStatus$
        - valid_position(str,str,int,AvailabilityStatus) RequestPosition$
        + add_damage_report(damage_report) None
        + add_return_inspection(inspection) None
        + reserve_items(warehouse_service) None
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
    class RentalRequestResult {
        - kind
        - message
        - positions
        + kind() Kind
        + message() str
        + positions() tuple
        + RentalRequestResult(Kind,str,positions)
        + read_success(positions) RentalRequestResult$
        + validation_failure(str) RentalRequestResult$
        + position_not_found(str) RentalRequestResult$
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
        - equipment
        - requested_quantity
        + availability_status
        + equipment()
        + requested_quantity() int
        + RequestItem(equipment,int)
    }
    class RequestPosition {
        - request_equipment_code
        - request_equipment_name
        - request_quantity
        - request_availability_status
        - contains_request_code
        + request_equipment_code() Any
        + request_equipment_name() Any
        + request_quantity() Any
        + request_availability_status() Any
        + contains_request_code() bool
        + RequestPosition(equipment,int)
        + from_request_values(Any,Any,Any,Any,bool) RequestPosition$
    }
    class Result {
        <<enumeration>>
        HEALTHY
        DAMAGED
    }
    class ReturnInspection {
        - id
        - equipment_item_id
        - result
        - damage_report
        + id() UUID
        + equipment_item_id() str
        + result() Result
        + damage_report()
        + ReturnInspection(str,Result,damage_report)
    }
    class EquipmentRepository {
        <<interface>>
        + find_equipment_by_id(str)*
        + find_item_by_id(str)*
        + find_all_equipment() list*
    }
    class InMemoryRentalRepository {
        - dict~UUID,object~ requests
        - dict~str,object~ equipment_by_id
        + InMemoryRentalRepository()
        + add_equipment(equipment) None
        + save(request)
        + find_by_id(UUID)
        + find_all() list
        + find_equipment_by_id(str)
        + find_item_by_id(str)
        + find_all_equipment() list
    }
    class RentalRequestRepository {
        <<interface>>
        + save(request)*
        + find_by_id(UUID)*
        + find_all() list*
    }
    class Installer {
        - installation_service
        - availability_service
        + role_name() str
        + Installer(str,str,installation_service,availability_service)
        + start_installation(request)
        + complete_installation(request)
        + start_dismantling(request)
        + check_availability(request) dict~str,int~
    }
    class Organizer {
        - rental_request_service
        - availability_service
        + role_name() str
        + Organizer(str,str,rental_request_service,availability_service)
        + create_request(event)
        + add_position(request,str,int)
        + check_availability(request) dict~str,int~
    }
    class RentalManager {
        - availability_service
        - equipment_set_service
        - damage_service
        + role_name() str
        + RentalManager(str,str,availability_service,equipment_set_service,damage_service)
        + check_availability(request) dict~str,int~
        + form_equipment_set(request) OperationResult
        + report_damage(request,str,str) OperationResult
        + complete_return(request) OperationResult
        + complete_return_with_inspection(request,str) OperationResult
    }
    class AvailabilityService {
        <<interface>>
        + check_availability(request) dict~str,int~*
    }
    class DamageService {
        - equipment_repository
        + DamageService(equipment_repository)
        + report_damage(request,str,str) OperationResult
        + mark_item_inspected(request,str) OperationResult
    }
    class EquipmentSetService {
        - equipment_repository
        - request_repository
        - availability_service
        + EquipmentSetService(equipment_repository,request_repository,availability_service)
        + form_set(request) OperationResult
        + complete_return(request) OperationResult
    }
    class IEquipmentAvailability {
        <<interface>>
        + check_availability(request) dict~str,int~*
    }
    class InMemoryAvailabilityService {
        - request_repository
        + InMemoryAvailabilityService(request_repository)
        + check_availability(request) dict~str,int~
    }
    class InstallationService {
        + start_installation(request) OperationResult
        + complete_installation(request) OperationResult
        + start_dismantling(request) OperationResult
    }
    class OperationResult {
        - success
        - message
        + message() str
        + OperationResult(bool,str)
        + success(str) OperationResult$
        + failure(str) OperationResult$
        + is_success() bool
    }
    class PositionStorageException {
        + PositionStorageException(str)
    }
    class PositionStorageService {
        <<interface>>
        + prepare_current_data_set() None*
        + save_position(request,position) None*
        + read_positions() list~RequestPositionRow~*
        + update_position(str,position) None*
        + delete_position(str) None*
    }
    class RentalRequestFactory {
        <<interface>>
        + create(event)*
    }
    class RentalRequestService {
        - request_repository
        - equipment_repository
        - rental_request_factory
        + RentalRequestService(request_repository,equipment_repository,rental_request_factory)
        + create_request(event) OperationResult
        + find_by_id(UUID)
        + add_position(request,str,int) OperationResult
    }
    class RequestPositionRow {
        <<dataclass>>
        + str rental_request_id
        + str equipment_code
        + str equipment_name
        + int requested_quantity
        + str availability_status
    }
    class WarehouseService {
        <<interface>>
        + get_available_quantity(str) int*
        + reserve(item) bool*
        + release(item) None*
    }
    class AwaitingInspectionState {
        + can_form_equipment_set() bool
        + can_start_installation() bool
        + can_complete_installation() bool
        + can_start_dismantling() bool
        + can_report_damage() bool
        + can_complete_return() bool
        + form_equipment_set(request) None
        + start_installation(request) None
        + complete_installation(request) None
        + start_dismantling(request) None
        + complete_return(request) None
    }
    class CompletedState {
        + can_form_equipment_set() bool
        + can_start_installation() bool
        + can_complete_installation() bool
        + can_start_dismantling() bool
        + can_report_damage() bool
        + can_complete_return() bool
        + form_equipment_set(request) None
        + start_installation(request) None
        + complete_installation(request) None
        + start_dismantling(request) None
        + complete_return(request) None
    }
    class EquipmentSetReadyState {
        + can_form_equipment_set() bool
        + can_start_installation() bool
        + can_complete_installation() bool
        + can_start_dismantling() bool
        + can_report_damage() bool
        + can_complete_return() bool
        + form_equipment_set(request) None
        + start_installation(request) None
        + complete_installation(request) None
        + start_dismantling(request) None
        + complete_return(request) None
    }
    class InstallationState {
        - installation_completed
        + InstallationState()
        + can_form_equipment_set() bool
        + can_start_installation() bool
        + can_complete_installation() bool
        + can_start_dismantling() bool
        + can_report_damage() bool
        + can_complete_return() bool
        + form_equipment_set(request) None
        + start_installation(request) None
        + complete_installation(request) None
        + start_dismantling(request) None
        + complete_return(request) None
    }
    class NewState {
        + can_form_equipment_set() bool
        + can_start_installation() bool
        + can_complete_installation() bool
        + can_start_dismantling() bool
        + can_report_damage() bool
        + can_complete_return() bool
        + form_equipment_set(request) None
        + start_installation(request) None
        + complete_installation(request) None
        + start_dismantling(request) None
        + complete_return(request) None
    }
    class RentalRequestState {
        <<interface>>
        + can_form_equipment_set() bool*
        + can_start_installation() bool*
        + can_complete_installation() bool*
        + can_start_dismantling() bool*
        + can_report_damage() bool*
        + can_complete_return() bool*
        + form_equipment_set(request) None*
        + start_installation(request) None*
        + complete_installation(request) None*
        + start_dismantling(request) None*
        + complete_return(request) None*
    }
}

namespace view {
    class EventRentalWebResponse {
        <<dataclass>>
        + int status_code
        + dict~str,Any~ data
    }
    class EventRentalWebView {
        + read(RentalRequestResult) EventRentalWebResponse
        + mutation(RentalRequestResult) EventRentalWebResponse
        + malformed_request() EventRentalWebResponse
        + internal_server_error() EventRentalWebResponse
        - position_data(position) dict$
        - message(int,str) EventRentalWebResponse$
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
        - rental_request
        - view
        + EventRentalController(rental_request,view)
        + read() EventRentalWebResponse
        + create(Any,Any,Any,Any) EventRentalWebResponse
        + update(str,Any,bool,Any,Any,Any) EventRentalWebResponse
        + delete(str) EventRentalWebResponse
        + malformed_request() EventRentalWebResponse
        + internal_server_error() EventRentalWebResponse
    }
}

namespace infrastructure {
    class EventRentalModule {
        - database_path
        - connection
        - PositionStorageService position_storage_service
        - EventRentalWebServer web_server
        + EventRentalModule(str | Path,Connection)
        + connection() Connection
        + position_storage_service() PositionStorageService
        + web_server() EventRentalWebServer
    }
    class ModuleRentalRequestFactory {
        - module
        + ModuleRentalRequestFactory(module)
        + create(event) RentalRequest
    }
    class main {
        <<module>>
        + main() int
        + report_failure(str) int
        + failure_message(BaseException) str
        - is_bind_error(BaseException) bool
        - has_cause(BaseException,predicate) bool
        - ensure_loaded(RentalRequestResult) None
        - stop_and_close(server,connection) None
        + run() None
    }
    class SQLitePositionStorageService {
        - connection
        + SQLitePositionStorageService(Connection)
        + prepare_current_data_set() None
        + save_position(request,position) None
        + read_positions() list~RequestPositionRow~
        + update_position(str,position) None
        + delete_position(str) None
    }
    class EventRentalWebServer {
        <<interface>>
        + start(controller,int) None*
        + stop() None*
    }
    class FastAPIEventRentalWebServer {
        - controller
        - Server server
        - Thread thread
        - list~socket~ sockets
        + FastAPIEventRentalWebServer()
        + create_app(controller) FastAPI
        + start(controller,int) None
        - bind(int) list~socket~$
        + stop() None
        - handle_mutation(body,str) EventRentalWebResponse
        - guarded(action) EventRentalWebResponse
        - value(dict,str)$
        - write(EventRentalWebResponse) JSONResponse$
    }
    class Connection {
        <<external>>
        + execute(str,tuple) Cursor
        + close() None
    }
    class FastAPI {
        <<external>>
        + get(str)
        + post(str)
        + put(str)
        + delete(str)
        + mount(str,StaticFiles)
    }
    class Server {
        <<external>>
        + run(list~socket~) None
        + bool should_exit
        + bool started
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
    EventRentalWebServer <|.. FastAPIEventRentalWebServer
    FastAPIEventRentalWebServer --> EventRentalController
    EventRentalModule --> PositionStorageService
    EventRentalModule --> EventRentalWebServer
    EventRentalModule ..> Connection
    ModuleRentalRequestFactory ..> RentalRequest
    main ..> EventRentalModule
    main ..> ModuleRentalRequestFactory
    main ..> EventRentalWebServer
    main ..> Connection
    RentalRequestFactory <|.. ModuleRentalRequestFactory
    ModuleRentalRequestFactory --> EventRentalModule
    FastAPIEventRentalWebServer ..> FastAPI
    FastAPIEventRentalWebServer --> Server
```
