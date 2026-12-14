# UML: діаграма послідовностей

```mermaid
sequenceDiagram
    autonumber
    actor User as Користувач

    box infrastructure
        participant Main
        participant Injector
        participant EventRentalModule
        participant GuiceRentalRequestFactory
        participant EventRentalWebServer
        participant JavalinEventRentalWebServer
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

    Main->>Injector: createInjector(EventRentalModule)
    Injector->>EventRentalModule: зв'язати singleton Connection, сховище й вебсервер
    EventRentalModule->>Connection: відкрити target/eventrental.db
    EventRentalModule-->>Injector: готові залежності
    Main->>PositionStorageService: prepareCurrentDataSet()
    PositionStorageService->>SQLitePositionStorageService: створити таблицю, якщо її немає
    SQLitePositionStorageService->>Connection: CREATE TABLE IF NOT EXISTS
    Main->>GuiceRentalRequestFactory: create(Event «Корпоративна конференція»)
    GuiceRentalRequestFactory->>Injector: створити RentalRequest для Event
    Injector-->>Main: RentalRequest
    Main->>RentalRequest: readPositions()
    RentalRequest->>PositionStorageService: readPositions()
    PositionStorageService->>SQLitePositionStorageService: SELECT усіх позицій
    SQLitePositionStorageService->>Connection: читання рядків
    Connection-->>RentalRequest: RequestPositionRow[]
    RentalRequest-->>Main: READ_SUCCESS і RequestPosition[]
    Main->>EventRentalController: new(request, view)
    Main->>EventRentalWebServer: start(controller, 8080)
    EventRentalWebServer->>JavalinEventRentalWebServer: зареєструвати маршрути й ресурси
    JavalinEventRentalWebServer-->>Main: сервер запущено

    User->>WebPage: відкрити сторінку
    WebPage->>JavalinEventRentalWebServer: GET /api/EventRental
    JavalinEventRentalWebServer->>EventRentalController: read()
    EventRentalController->>RentalRequest: readPositions()
    RentalRequest->>PositionStorageService: readPositions()
    PositionStorageService->>SQLitePositionStorageService: читати всі рядки
    SQLitePositionStorageService->>Connection: SELECT
    Connection-->>RentalRequest: RequestPosition[]
    RentalRequest-->>EventRentalController: READ_SUCCESS і RequestPosition[]
    EventRentalController->>EventRentalWebView: read(result)
    EventRentalWebView->>EventRentalWebResponse: HTTP 200 та positions JSON
    EventRentalWebResponse-->>WebPage: показати рядки або «Позицій заявки ще немає»

    User->>WebPage: надіслати форму додавання
    WebPage->>JavalinEventRentalWebServer: POST /api/EventRental з JSON
    JavalinEventRentalWebServer->>EventRentalController: передати розібрані значення
    EventRentalController->>RequestPosition: fromRequestValues(...)
    RequestPosition-->>EventRentalController: зберегти значення без перевірки
    EventRentalController->>RentalRequest: addRequestPosition(position)
    RentalRequest->>RentalRequest: перевірити R6, R1, R2, R3, R4
    RentalRequest->>PositionStorageService: savePosition(request, position)
    PositionStorageService->>SQLitePositionStorageService: INSERT позиції
    SQLitePositionStorageService->>Connection: записати рядок
    Connection-->>RentalRequest: успіх збереження
    RentalRequest-->>EventRentalController: POSITION_ADDED
    EventRentalController->>EventRentalWebView: mutation(result)
    EventRentalWebView->>EventRentalWebResponse: HTTP 201 та message
    EventRentalWebResponse-->>WebPage: показати повідомлення про успіх
    WebPage->>JavalinEventRentalWebServer: повторний GET списку
    JavalinEventRentalWebServer-->>WebPage: HTTP 200 з актуальними позиціями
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
    WebPage->>JavalinEventRentalWebServer: PUT /api/EventRental/{equipmentCode}
    JavalinEventRentalWebServer->>EventRentalController: шлях та значення тіла
    EventRentalController->>RequestPosition: fromRequestValues(...)
    EventRentalController->>RentalRequest: updateRequestPosition(pathCode, position)
    RentalRequest->>RentalRequest: перевірити R6, R7, R1, R2, R3, R5
    RentalRequest->>PositionStorageService: updatePosition(pathCode, position)
    PositionStorageService->>SQLitePositionStorageService: UPDATE за equipmentCode
    SQLitePositionStorageService->>Connection: записати зміни
    RentalRequest-->>EventRentalController: POSITION_UPDATED
    EventRentalController->>EventRentalWebView: mutation(result)
    EventRentalWebView-->>WebPage: HTTP 200, українське повідомлення
    WebPage->>JavalinEventRentalWebServer: повторний GET списку
    JavalinEventRentalWebServer-->>WebPage: актуальний список
    alt відсутній код або R1/R2/R3/R5
        RentalRequest-->>EventRentalController: NOT_FOUND або VALIDATION_FAILURE
        EventRentalWebView-->>WebPage: HTTP 404 або 400, позиція не змінена
    end

    User->>WebPage: видалити позицію
    WebPage->>JavalinEventRentalWebServer: DELETE /api/EventRental/{equipmentCode}
    JavalinEventRentalWebServer->>EventRentalController: delete(pathCode)
    EventRentalController->>RentalRequest: removeRequestPosition(pathCode)
    RentalRequest->>RentalRequest: перевірити R6 та R7
    RentalRequest->>PositionStorageService: deletePosition(pathCode)
    PositionStorageService->>SQLitePositionStorageService: DELETE за equipmentCode
    SQLitePositionStorageService->>Connection: видалити рядок
    RentalRequest-->>EventRentalController: POSITION_DELETED
    EventRentalController->>EventRentalWebView: mutation(result)
    EventRentalWebView-->>WebPage: HTTP 200, українське повідомлення
    WebPage->>JavalinEventRentalWebServer: повторний GET списку
    JavalinEventRentalWebServer-->>WebPage: список без видаленої позиції
    alt код відсутній або зміна заборонена
        EventRentalWebView-->>WebPage: HTTP 404 або HTTP 409 без зміни даних
    end

    User->>Main: Ctrl+C
    Main->>EventRentalWebServer: stop()
    Main->>Connection: close()
```
