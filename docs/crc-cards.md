# CRC-картки класів EventRental

Картки описують усі класи й інтерфейси у поточній діаграмі класів. Робочий файл `crc.xlsx` збережено окремо для оновлення.

## AvailabilityStatus

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати повну, часткову або відсутню доступність позиції. | `RequestItem`, `InMemoryAvailabilityService` |

## DamageReport

| Відповідальності | Співпрацює з |
|---|---|
| Фіксувати UUID, заявку, пошкоджену одиницю, опис та час реєстрації. | `RentalRequest`, `EquipmentItem`, `DamageService` |

## Equipment

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати тип, назву, категорію та список конкретних одиниць обладнання. | `EquipmentItem`, `RequestItem`, `EquipmentRepository` |

## EquipmentItem

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати ID, тип, стан, звіт пошкодження й ID заявки-резервувальника. | `Equipment`, `EquipmentItemStatus`, `DamageReport`, `EquipmentSet`, `WarehouseService` |

## EquipmentItemStatus

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати AVAILABLE, RESERVED, IN_USE і DAMAGED для одиниці обладнання. | `EquipmentItem`, `EquipmentSetService`, `InstallationService`, `DamageService` |

## EquipmentSet

| Відповідальності | Співпрацює з |
|---|---|
| Утримувати одиниці комплекту та унікальні результати перевірки; визначати повноту перевірки. | `RentalRequest`, `EquipmentItem`, `ReturnInspection` |

## Event

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати назву, місце та дату заходу й порівнювати події за цими значеннями. | `RentalRequest`, `LocalDate` |

## RentalParticipant

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати ID і ім'я учасника та надавати базовий опис ролі. | `Organizer`, `RentalManager`, `Installer` |

## RentalRequest

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати стан і колекцію позицій; перевіряти R1–R7 та змінювати пам'ять лише після успіху сховища. | `Event`, `RequestPosition`, `RentalRequestResult`, `PositionStorageService`, `EquipmentSet`, `DamageReport`, `ReturnInspection` |

## RentalRequestResult

| Відповідальності | Співпрацює з |
|---|---|
| Передавати типізований результат, українське пояснення та список RequestPosition для читання. | `RentalRequest`, `EventRentalWebView`, `RequestPosition`, `Kind` |

## Kind

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати окремі успіхи читання, додавання, виправлення й видалення, а також види відмов. | `RentalRequestResult`, `RentalRequest`, `EventRentalWebView` |

## RentalRequestStatus

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати п'ять станів життєвого циклу заявки без додаткових станів. | `RentalRequest`, `RentalRequestState` |

## RequestItem

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати вибране обладнання, потрібну кількість і статус доступності позиції. | `Equipment`, `AvailabilityStatus`, `RequestPosition`, `InMemoryAvailabilityService` |

## RequestPosition

| Відповідальності | Співпрацює з |
|---|---|
| Представляти позицію й без перевірки зберігати сирі значення вебзапиту; залишати чинні перевіряючі конструктори. | `RequestItem`, `Equipment`, `RentalRequest` |

## ReturnInspection

| Відповідальності | Співпрацює з |
|---|---|
| Представляти результат перевірки конкретної одиниці та пов'язаний звіт про пошкодження. | `Result`, `DamageReport`, `EquipmentSet`, `RentalRequest` |

## Result

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати результати перевірки HEALTHY і DAMAGED. | `ReturnInspection` |

## EquipmentRepository

| Відповідальності | Співпрацює з |
|---|---|
| Надавати контракт пошуку типу, одиниці та повного каталогу. | `Equipment`, `EquipmentItem`, `InMemoryRentalRepository`, сервіси |

## InMemoryRentalRepository

| Відповідальності | Співпрацює з |
|---|---|
| Реалізувати обидва контракти репозиторію, утримуючи заявки й каталог у мапах пам'яті. | `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Equipment`, `EquipmentItem` |

## RentalRequestRepository

| Відповідальності | Співпрацює з |
|---|---|
| Надавати контракт збереження, пошуку та переліку заявок. | `RentalRequest`, `InMemoryRentalRepository`, сервіси |

## Installer

| Відповідальності | Співпрацює з |
|---|---|
| Починати монтаж, фіксувати його завершення та виконувати демонтаж. | `RentalParticipant`, `InstallationService`, `AvailabilityService`, `RentalRequest` |

## Organizer

| Відповідальності | Співпрацює з |
|---|---|
| Створювати заявку, додавати позиції та делегувати перевірку доступності. | `RentalParticipant`, `RentalRequestService`, `AvailabilityService`, `Event`, `RentalRequest` |

## RentalManager

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти доступність, формувати комплект, реєструвати пошкодження та підтверджувати перевірку повернення. | `RentalParticipant`, `AvailabilityService`, `EquipmentSetService`, `DamageService`, `RentalRequest` |

## AvailabilityService

| Відповідальності | Співпрацює з |
|---|---|
| Уточнювати контракт доступності для сервісного шару. | `IEquipmentAvailability`, `InMemoryAvailabilityService`, `EquipmentSetService` |

## DamageService

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти одиницю комплекту й опис, створювати звіт пошкодження або результат справної перевірки. | `EquipmentRepository`, `RentalRequest`, `EquipmentSet`, `EquipmentItem`, `DamageReport`, `ReturnInspection`, `OperationResult` |

## EquipmentSetService

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти доступність, формувати комплект без часткового резервування та завершувати повернення після повної перевірки. | `EquipmentRepository`, `RentalRequestRepository`, `AvailabilityService`, `EquipmentSet`, `RentalRequestState`, `OperationResult` |

## IEquipmentAvailability

| Відповідальності | Співпрацює з |
|---|---|
| Визначати спільний контракт перевірки доступності заявки. | `AvailabilityService`, `Organizer`, `RentalManager`, `Installer` |

## InMemoryAvailabilityService

| Відповідальності | Співпрацює з |
|---|---|
| Підраховувати доступні одиниці для кожної позиції з урахуванням дати, стану та комплектів інших заявок. | `AvailabilityService`, `RentalRequestRepository`, `RentalRequest`, `RequestItem`, `EquipmentItem` |

## InstallationService

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти дозволені операції монтажу й демонтажу та оновлювати стан обладнання під час монтажу. | `RentalRequest`, `RentalRequestState`, `EquipmentItem`, `EquipmentItemStatus`, `OperationResult` |

## OperationResult

| Відповідальності | Співпрацює з |
|---|---|
| Повертати успіх або відмову з поясненням для операцій предметних сервісів. | `Organizer`, `RentalManager`, `Installer`, `RentalRequestService`, `EquipmentSetService`, `DamageService` |

## PositionStorageException

| Відповідальності | Співпрацює з |
|---|---|
| Повідомляти моделі про помилки підготовки, читання, запису, виправлення й видалення сховища. | `SQLitePositionStorageService`, `RentalRequest` |

## PositionStorageService

| Відповідальності | Співпрацює з |
|---|---|
| Визначати читання, додавання, виправлення й видалення позицій без залежності від SQLite. | `RentalRequest`, `RequestPosition`, `RequestPositionRow`, `SQLitePositionStorageService` |

## RentalRequestFactory

| Відповідальності | Співпрацює з |
|---|---|
| Створювати `RentalRequest` для runtime-події без залежності сервісу від конкретного механізму DI. | `RentalRequestService`, `ModuleRentalRequestFactory`, `Event` |

## RentalRequestService

| Відповідальності | Співпрацює з |
|---|---|
| Створювати заявки через `RentalRequestFactory`, зберігати їх, додавати позиції з каталогу та шукати за UUID; розділяти помилки валідації й збереження. | `RentalRequestFactory`, `PositionStorageException`, `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Event`, `RequestPosition`, `OperationResult` |

## RequestPositionRow

| Відповідальності | Співпрацює з |
|---|---|
| Переносити рядкові дані позиції між реалізацією сховища та моделлю. | `PositionStorageService`, `SQLitePositionStorageService`, `RentalRequest` |

## WarehouseService

| Відповідальності | Співпрацює з |
|---|---|
| Визначати кількість на складі й контрактно резервувати або звільняти одиницю. | `EquipmentItem`, `RentalRequest.reserveItems` |

## AwaitingInspectionState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти реєстрацію пошкодження й завершення повернення після перевірок. | `RentalRequestState`, `RentalRequest`, `DamageService`, `EquipmentSetService`, `CompletedState` |

## CompletedState

| Відповідальності | Співпрацює з |
|---|---|
| Відхиляти повторне комплектування, монтаж, демонтаж, пошкодження та повернення завершеної заявки. | `RentalRequestState`, `RentalRequest` |

## EquipmentSetReadyState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти початок монтажу та переводити заявку в INSTALLATION_IN_PROGRESS. | `RentalRequestState`, `RentalRequest`, `InstallationState` |

## InstallationState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти одноразове завершення монтажу, а після нього — демонтаж до AWAITING_INSPECTION. | `RentalRequestState`, `RentalRequest`, `AwaitingInspectionState` |

## NewState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти формування комплекту; відхиляти монтаж до комплектування. | `RentalRequestState`, `RentalRequest`, `EquipmentSetService` |

## RentalRequestState

| Відповідальності | Співпрацює з |
|---|---|
| Визначати дозволені операції та переходи заявки у кожному стані. | `NewState`, `EquipmentSetReadyState`, `InstallationState`, `AwaitingInspectionState`, `CompletedState`, `RentalRequest` |

## EventRentalWebResponse

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати код стану й дані HTTP-відповіді без типів FastAPI. | `EventRentalWebView`, `FastAPIEventRentalWebServer` |

## EventRentalWebView

| Відповідальності | Співпрацює з |
|---|---|
| Відображати типізовані результати моделі в HTTP-коди й JSON; формувати помилки запиту та сервера українською. | `RentalRequestResult`, `EventRentalWebResponse`, `WebPage` |

## WebPage

| Відповідальності | Співпрацює з |
|---|---|
| Надавати форму та таблицю позицій; керувати режимами додавання/виправлення й показом повідомлень. | `EventRentalWebView`, `EventRentalController`, `EventRentalWebServer` |

## EventRentalController

| Відповідальності | Співпрацює з |
|---|---|
| Створювати RequestPosition з розібраних значень, передавати операції RentalRequest і доменні результати вигляду; не валідовувати дані. | `RentalRequest`, `RequestPosition`, `EventRentalWebView` |

## EventRentalModule

| Відповідальності | Співпрацює з |
|---|---|
| Композиційний корінь: надавати singleton SQLite-з'єднання (`data/eventrental.db`) і єдині екземпляри PositionStorageService та EventRentalWebServer з інфраструктурними реалізаціями. | `PositionStorageService`, `SQLitePositionStorageService`, `EventRentalWebServer`, `FastAPIEventRentalWebServer`, `Connection` |

## ModuleRentalRequestFactory

| Відповідальності | Співпрацює з |
|---|---|
| Створювати `RentalRequest` для runtime-`Event` зі сховищем композиційного кореня; доменні помилки передавати без обгортки. | `EventRentalModule`, `RentalRequest`, `RentalRequestFactory`, `Event` |

## main

| Відповідальності | Співпрацює з |
|---|---|
| Модуль запуску: скласти залежності через EventRentalModule, створити подію й заявку через ModuleRentalRequestFactory, скласти MVC, запустити сервер на 8080 і керувати життєвим циклом сервера та SQLite-з'єднання; друкувати українські відмови запуску з кодом 1. | `EventRentalModule`, `ModuleRentalRequestFactory`, `EventRentalWebServer`, `EventRentalController`, `Connection` |

## SQLitePositionStorageService

| Відповідальності | Співпрацює з |
|---|---|
| Створювати таблицю за потреби та виконувати параметризовані CRUD-операції за кодом обладнання; перетворювати помилки sqlite3 на PositionStorageException. | `Connection`, `PositionStorageService`, `RequestPositionRow`, `PositionStorageException` |

## EventRentalWebServer

| Відповідальності | Співпрацює з |
|---|---|
| Оголошувати запуск з контролером і портом та зупинку сервера без залежності від вебфреймворка. | `main`, `EventRentalController`, `FastAPIEventRentalWebServer` |

## FastAPIEventRentalWebServer

| Відповідальності | Співпрацює з |
|---|---|
| Реалізувати маршрути, спільний розбір JSON, статичні ресурси й передачу відповідей MVC; обробляти неочікувані винятки через контролер; запускати Uvicorn на порту в окремому потоці й зупиняти його. | `EventRentalWebServer`, `EventRentalController`, `EventRentalWebResponse`, `FastAPI`, `Server` |

## FastAPI

| Відповідальності | Співпрацює з |
|---|---|
| Зовнішній вебфреймворк: реєструвати HTTP-маршрути й віддавати статичні файли сторінки. | `FastAPIEventRentalWebServer` |

## Server

| Відповідальності | Співпрацює з |
|---|---|
| Зовнішній ASGI-сервер Uvicorn: обслуговувати HTTP-з'єднання на відкритих сокетах до запиту зупинки. | `FastAPIEventRentalWebServer` |

## Connection

| Відповідальності | Співпрацює з |
|---|---|
| Надавати спільне з'єднання `sqlite3` для SQLite-операцій і закриватися після завершення застосунку. | `EventRentalModule`, `SQLitePositionStorageService`, `main` |
