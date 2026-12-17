# UML: діаграма послідовностей

```mermaid
sequenceDiagram
    autonumber
    actor User as Користувач

    box infrastructure
        participant main
        participant EventRentalModule
        participant ModuleRentalRequestFactory
        participant EventRentalWebServer
        participant FastAPIEventRentalWebServer
        participant SQLitePositionStorageService
        participant Connection
    end
    box model
        participant RentalRequest
        participant RequestPosition
        participant PositionStorageService
    end
    box view
        participant WebPage
        participant EventRentalWebView
        participant EventRentalWebResponse
    end
    box controller
        participant EventRentalController
    end

    main->>EventRentalModule: EventRentalModule()
    main->>EventRentalModule: connection(), position_storage_service(), web_server()
    EventRentalModule->>Connection: sqlite3.connect(data/eventrental.db)
    EventRentalModule-->>main: singleton Connection, сховище й вебсервер
    main->>PositionStorageService: prepare_current_data_set()
    PositionStorageService->>SQLitePositionStorageService: створити таблицю, якщо її немає
    SQLitePositionStorageService->>Connection: CREATE TABLE IF NOT EXISTS
    main->>ModuleRentalRequestFactory: create(Event «Корпоративна конференція»)
    ModuleRentalRequestFactory->>EventRentalModule: position_storage_service()
    ModuleRentalRequestFactory-->>main: RentalRequest(event, storage)
    main->>RentalRequest: read_positions()
    RentalRequest->>PositionStorageService: read_positions()
    PositionStorageService->>SQLitePositionStorageService: SELECT усіх позицій
    SQLitePositionStorageService->>Connection: читання рядків
    Connection-->>RentalRequest: RequestPositionRow[]
    RentalRequest-->>main: READ_SUCCESS і RequestPosition[]
    main->>EventRentalController: EventRentalController(request, view)
    main->>EventRentalWebServer: start(controller, 8080)
    EventRentalWebServer->>FastAPIEventRentalWebServer: create_app(controller): маршрути й static/
    FastAPIEventRentalWebServer->>FastAPIEventRentalWebServer: bind :8080, uvicorn.Server у потоці
    FastAPIEventRentalWebServer-->>main: сервер запущено
    main->>User: «Вебсервер запущено: http://localhost:8080/»

    User->>WebPage: відкрити сторінку
    WebPage->>FastAPIEventRentalWebServer: GET /api/EventRental
    FastAPIEventRentalWebServer->>EventRentalController: read()
    EventRentalController->>RentalRequest: read_positions()
    RentalRequest->>PositionStorageService: read_positions()
    PositionStorageService->>SQLitePositionStorageService: читати всі рядки
    SQLitePositionStorageService->>Connection: SELECT
    Connection-->>RentalRequest: RequestPosition[]
    RentalRequest-->>EventRentalController: READ_SUCCESS і RequestPosition[]
    EventRentalController->>EventRentalWebView: read(result)
    EventRentalWebView->>EventRentalWebResponse: HTTP 200 та positions JSON
    EventRentalWebResponse-->>WebPage: показати рядки або «Позицій заявки ще немає»

    User->>WebPage: надіслати форму додавання
    WebPage->>FastAPIEventRentalWebServer: POST /api/EventRental з JSON
    FastAPIEventRentalWebServer->>EventRentalController: передати розібрані значення
    EventRentalController->>RequestPosition: from_request_values(...)
    RequestPosition-->>EventRentalController: зберегти значення без перевірки
    EventRentalController->>RentalRequest: add_request_position(position)
    RentalRequest->>RentalRequest: перевірити R6, R1, R2, R3, R4
    RentalRequest->>PositionStorageService: save_position(request, position)
    PositionStorageService->>SQLitePositionStorageService: INSERT позиції
    SQLitePositionStorageService->>Connection: записати рядок
    Connection-->>RentalRequest: успіх збереження
    RentalRequest-->>EventRentalController: POSITION_ADDED
    EventRentalController->>EventRentalWebView: mutation(result)
    EventRentalWebView->>EventRentalWebResponse: HTTP 201 та message
    EventRentalWebResponse-->>WebPage: показати повідомлення про успіх
    WebPage->>FastAPIEventRentalWebServer: повторний GET списку
    FastAPIEventRentalWebServer-->>WebPage: HTTP 200 з актуальними позиціями
    alt порушено R1, R2, R3 або R4
        RentalRequest-->>EventRentalController: VALIDATION_FAILURE з конкретним полем/кодом
        EventRentalController->>EventRentalWebView: mutation(result)
        EventRentalWebView-->>WebPage: HTTP 400 з українською причиною, без змін
    else заявка не у стані NEW
        RentalRequest-->>EventRentalController: STATE_CHANGE_FORBIDDEN
        EventRentalWebView-->>WebPage: HTTP 409, дані не змінено
    else відмова сховища
        SQLitePositionStorageService-->>RentalRequest: PositionStorageException
        RentalRequest-->>EventRentalController: STORAGE_FAILURE
        EventRentalWebView-->>WebPage: HTTP 500 з українським повідомленням
    end

    User->>WebPage: змінити наявну позицію
    WebPage->>FastAPIEventRentalWebServer: PUT /api/EventRental/{equipmentCode}
    FastAPIEventRentalWebServer->>EventRentalController: шлях та значення тіла
    EventRentalController->>RequestPosition: from_request_values(...)
    EventRentalController->>RentalRequest: update_request_position(path_code, position)
    RentalRequest->>RentalRequest: перевірити R6, R7, R1, R2, R3, R5
    RentalRequest->>PositionStorageService: update_position(path_code, position)
    PositionStorageService->>SQLitePositionStorageService: UPDATE за equipmentCode
    SQLitePositionStorageService->>Connection: записати зміни
    RentalRequest-->>EventRentalController: POSITION_UPDATED
    EventRentalController->>EventRentalWebView: mutation(result)
    EventRentalWebView-->>WebPage: HTTP 200, українське повідомлення
    WebPage->>FastAPIEventRentalWebServer: повторний GET списку
    FastAPIEventRentalWebServer-->>WebPage: актуальний список
    alt відсутній код або R1/R2/R3/R5
        RentalRequest-->>EventRentalController: NOT_FOUND або VALIDATION_FAILURE
        EventRentalWebView-->>WebPage: HTTP 404 або 400, позиція не змінена
    end

    User->>WebPage: видалити позицію
    WebPage->>FastAPIEventRentalWebServer: DELETE /api/EventRental/{equipmentCode}
    FastAPIEventRentalWebServer->>EventRentalController: delete(path_code)
    EventRentalController->>RentalRequest: remove_request_position(path_code)
    RentalRequest->>RentalRequest: перевірити R6 та R7
    RentalRequest->>PositionStorageService: delete_position(path_code)
    PositionStorageService->>SQLitePositionStorageService: DELETE за equipmentCode
    SQLitePositionStorageService->>Connection: видалити рядок
    RentalRequest-->>EventRentalController: POSITION_DELETED
    EventRentalController->>EventRentalWebView: mutation(result)
    EventRentalWebView-->>WebPage: HTTP 200, українське повідомлення
    WebPage->>FastAPIEventRentalWebServer: повторний GET списку
    FastAPIEventRentalWebServer-->>WebPage: список без видаленої позиції
    alt код відсутній або зміна заборонена
        EventRentalWebView-->>WebPage: HTTP 404 або HTTP 409 без зміни даних
    end

    User->>main: Ctrl+C
    main->>EventRentalWebServer: stop()
    main->>Connection: close()
```
