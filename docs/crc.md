# CRC-картки Python-реалізації

Картки зведено таблицею «клас - обов'язки - співвиконавці» за кодом у `src/eventrental`; докладні картки - у `crc-cards.md`.

| Клас | Обов'язки | Співвиконавці |
|---|---|---|
| `AvailabilityStatus` | Перелічувати повну, часткову або відсутню доступність позиції. | `RequestItem`, `InMemoryAvailabilityService` |
| `DamageReport` | Фіксувати UUID, заявку, пошкоджену одиницю, опис та час реєстрації. | `RentalRequest`, `EquipmentItem`, `DamageService` |
| `Equipment` | Зберігати тип, назву, категорію та список конкретних одиниць обладнання. | `EquipmentItem`, `RequestItem`, `EquipmentRepository` |
| `EquipmentItem` | Зберігати ID, тип, стан, звіт пошкодження й ID заявки-резервувальника. | `Equipment`, `EquipmentItemStatus`, `DamageReport`, `EquipmentSet`, `WarehouseService` |
| `EquipmentItemStatus` | Перелічувати AVAILABLE, RESERVED, IN_USE і DAMAGED для одиниці обладнання. | `EquipmentItem`, `EquipmentSetService`, `InstallationService`, `DamageService` |
| `EquipmentSet` | Утримувати одиниці комплекту та унікальні результати перевірки; визначати повноту перевірки. | `RentalRequest`, `EquipmentItem`, `ReturnInspection` |
| `Event` | Зберігати назву, місце та дату заходу й порівнювати події за цими значеннями. | `RentalRequest`, `LocalDate` |
| `RentalParticipant` | Зберігати ID і ім'я учасника та надавати базовий опис ролі. | `Organizer`, `RentalManager`, `Installer` |
| `RentalRequest` | Зберігати стан і колекцію позицій; перевіряти R1–R7 та змінювати пам'ять лише після успіху сховища. | `Event`, `RequestPosition`, `RentalRequestResult`, `PositionStorageService`, `EquipmentSet`, `DamageReport`, `ReturnInspection` |
| `RentalRequestResult` | Передавати типізований результат, українське пояснення та список RequestPosition для читання. | `RentalRequest`, `EventRentalWebView`, `RequestPosition`, `Kind` |
| `Kind` | Перелічувати окремі успіхи читання, додавання, виправлення й видалення, а також види відмов. | `RentalRequestResult`, `RentalRequest`, `EventRentalWebView` |
| `RentalRequestStatus` | Перелічувати п'ять станів життєвого циклу заявки без додаткових станів. | `RentalRequest`, `RentalRequestState` |
| `RequestItem` | Зберігати вибране обладнання, потрібну кількість і статус доступності позиції. | `Equipment`, `AvailabilityStatus`, `RequestPosition`, `InMemoryAvailabilityService` |
| `RequestPosition` | Представляти позицію й без перевірки зберігати сирі значення вебзапиту; залишати чинні перевіряючі конструктори. | `RequestItem`, `Equipment`, `RentalRequest` |
| `ReturnInspection` | Представляти результат перевірки конкретної одиниці та пов'язаний звіт про пошкодження. | `Result`, `DamageReport`, `EquipmentSet`, `RentalRequest` |
| `Result` | Перелічувати результати перевірки HEALTHY і DAMAGED. | `ReturnInspection` |
| `EquipmentRepository` | Надавати контракт пошуку типу, одиниці та повного каталогу. | `Equipment`, `EquipmentItem`, `InMemoryRentalRepository`, сервіси |
| `InMemoryRentalRepository` | Реалізувати обидва контракти репозиторію, утримуючи заявки й каталог у мапах пам'яті. | `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Equipment`, `EquipmentItem` |
| `RentalRequestRepository` | Надавати контракт збереження, пошуку та переліку заявок. | `RentalRequest`, `InMemoryRentalRepository`, сервіси |
| `Installer` | Починати монтаж, фіксувати його завершення та виконувати демонтаж. | `RentalParticipant`, `InstallationService`, `AvailabilityService`, `RentalRequest` |
| `Organizer` | Створювати заявку, додавати позиції та делегувати перевірку доступності. | `RentalParticipant`, `RentalRequestService`, `AvailabilityService`, `Event`, `RentalRequest` |
| `RentalManager` | Перевіряти доступність, формувати комплект, реєструвати пошкодження та підтверджувати перевірку повернення. | `RentalParticipant`, `AvailabilityService`, `EquipmentSetService`, `DamageService`, `RentalRequest` |
| `AvailabilityService` | Уточнювати контракт доступності для сервісного шару. | `IEquipmentAvailability`, `InMemoryAvailabilityService`, `EquipmentSetService` |
| `DamageService` | Перевіряти одиницю комплекту й опис, створювати звіт пошкодження або результат справної перевірки. | `EquipmentRepository`, `RentalRequest`, `EquipmentSet`, `EquipmentItem`, `DamageReport`, `ReturnInspection`, `OperationResult` |
| `EquipmentSetService` | Перевіряти доступність, формувати комплект без часткового резервування та завершувати повернення після повної перевірки. | `EquipmentRepository`, `RentalRequestRepository`, `AvailabilityService`, `EquipmentSet`, `RentalRequestState`, `OperationResult` |
| `IEquipmentAvailability` | Визначати спільний контракт перевірки доступності заявки. | `AvailabilityService`, `Organizer`, `RentalManager`, `Installer` |
| `InMemoryAvailabilityService` | Підраховувати доступні одиниці для кожної позиції з урахуванням дати, стану та комплектів інших заявок. | `AvailabilityService`, `RentalRequestRepository`, `RentalRequest`, `RequestItem`, `EquipmentItem` |
| `InstallationService` | Перевіряти дозволені операції монтажу й демонтажу та оновлювати стан обладнання під час монтажу. | `RentalRequest`, `RentalRequestState`, `EquipmentItem`, `EquipmentItemStatus`, `OperationResult` |
| `OperationResult` | Повертати успіх або відмову з поясненням для операцій предметних сервісів. | `Organizer`, `RentalManager`, `Installer`, `RentalRequestService`, `EquipmentSetService`, `DamageService` |
| `PositionStorageException` | Повідомляти моделі про помилки підготовки, читання, запису, виправлення й видалення сховища. | `SQLitePositionStorageService`, `RentalRequest` |
| `PositionStorageService` | Визначати читання, додавання, виправлення й видалення позицій без залежності від SQLite. | `RentalRequest`, `RequestPosition`, `RequestPositionRow`, `SQLitePositionStorageService` |
| `RentalRequestFactory` | Створювати `RentalRequest` для runtime-події без залежності сервісу від конкретного механізму DI. | `RentalRequestService`, `ModuleRentalRequestFactory`, `Event` |
| `RentalRequestService` | Створювати заявки через `RentalRequestFactory`, зберігати їх, додавати позиції з каталогу та шукати за UUID; розділяти помилки валідації й збереження. | `RentalRequestFactory`, `PositionStorageException`, `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Event`, `RequestPosition`, `OperationResult` |
| `RequestPositionRow` | Переносити рядкові дані позиції між реалізацією сховища та моделлю. | `PositionStorageService`, `SQLitePositionStorageService`, `RentalRequest` |
| `WarehouseService` | Визначати кількість на складі й контрактно резервувати або звільняти одиницю. | `EquipmentItem`, `RentalRequest.reserveItems` |
| `AwaitingInspectionState` | Дозволяти реєстрацію пошкодження й завершення повернення після перевірок. | `RentalRequestState`, `RentalRequest`, `DamageService`, `EquipmentSetService`, `CompletedState` |
| `CompletedState` | Відхиляти повторне комплектування, монтаж, демонтаж, пошкодження та повернення завершеної заявки. | `RentalRequestState`, `RentalRequest` |
| `EquipmentSetReadyState` | Дозволяти початок монтажу та переводити заявку в INSTALLATION_IN_PROGRESS. | `RentalRequestState`, `RentalRequest`, `InstallationState` |
| `InstallationState` | Дозволяти одноразове завершення монтажу, а після нього — демонтаж до AWAITING_INSPECTION. | `RentalRequestState`, `RentalRequest`, `AwaitingInspectionState` |
| `NewState` | Дозволяти формування комплекту; відхиляти монтаж до комплектування. | `RentalRequestState`, `RentalRequest`, `EquipmentSetService` |
| `RentalRequestState` | Визначати дозволені операції та переходи заявки у кожному стані. | `NewState`, `EquipmentSetReadyState`, `InstallationState`, `AwaitingInspectionState`, `CompletedState`, `RentalRequest` |
| `EventRentalWebResponse` | Зберігати код стану й дані HTTP-відповіді без типів FastAPI. | `EventRentalWebView`, `FastAPIEventRentalWebServer` |
| `EventRentalWebView` | Відображати типізовані результати моделі в HTTP-коди й JSON; формувати помилки запиту та сервера українською. | `RentalRequestResult`, `EventRentalWebResponse`, `WebPage` |
| `WebPage` | Надавати форму та таблицю позицій; керувати режимами додавання/виправлення й показом повідомлень. | `EventRentalWebView`, `EventRentalController`, `EventRentalWebServer` |
| `EventRentalController` | Створювати RequestPosition з розібраних значень, передавати операції RentalRequest і доменні результати вигляду; не валідовувати дані. | `RentalRequest`, `RequestPosition`, `EventRentalWebView` |
| `EventRentalModule` | Композиційний корінь: надавати singleton SQLite-з'єднання (`data/eventrental.db`) і єдині екземпляри PositionStorageService та EventRentalWebServer з інфраструктурними реалізаціями. | `PositionStorageService`, `SQLitePositionStorageService`, `EventRentalWebServer`, `FastAPIEventRentalWebServer`, `Connection` |
| `ModuleRentalRequestFactory` | Створювати `RentalRequest` для runtime-`Event` зі сховищем композиційного кореня; доменні помилки передавати без обгортки. | `EventRentalModule`, `RentalRequest`, `RentalRequestFactory`, `Event` |
| `main` | Модуль запуску: скласти залежності через EventRentalModule, створити подію й заявку через ModuleRentalRequestFactory, скласти MVC, запустити сервер на 8080 і керувати життєвим циклом сервера та SQLite-з'єднання; друкувати українські відмови запуску з кодом 1. | `EventRentalModule`, `ModuleRentalRequestFactory`, `EventRentalWebServer`, `EventRentalController`, `Connection` |
| `SQLitePositionStorageService` | Створювати таблицю за потреби та виконувати параметризовані CRUD-операції за кодом обладнання; перетворювати помилки sqlite3 на PositionStorageException. | `Connection`, `PositionStorageService`, `RequestPositionRow`, `PositionStorageException` |
| `EventRentalWebServer` | Оголошувати запуск з контролером і портом та зупинку сервера без залежності від вебфреймворка. | `main`, `EventRentalController`, `FastAPIEventRentalWebServer` |
| `FastAPIEventRentalWebServer` | Реалізувати маршрути, спільний розбір JSON, статичні ресурси й передачу відповідей MVC; обробляти неочікувані винятки через контролер; запускати Uvicorn на порту в окремому потоці й зупиняти його. | `EventRentalWebServer`, `EventRentalController`, `EventRentalWebResponse`, `FastAPI`, `Server` |
| `FastAPI` | Зовнішній вебфреймворк: реєструвати HTTP-маршрути й віддавати статичні файли сторінки. | `FastAPIEventRentalWebServer` |
| `Server` | Зовнішній ASGI-сервер Uvicorn: обслуговувати HTTP-з'єднання на відкритих сокетах до запиту зупинки. | `FastAPIEventRentalWebServer` |
| `Connection` | Надавати спільне з'єднання `sqlite3` для SQLite-операцій і закриватися після завершення застосунку. | `EventRentalModule`, `SQLitePositionStorageService`, `main` |
