# CRC-картки класів EventRental

Картки описують усі типи з `src/main/java/com/eventrental/`. Відповідальності та співпраця синхронізовані з аркушами книги `crc.xlsx`.

## Main

| Відповідальності | Співпрацює з |
|---|---|
| Створити Guice Injector, вручну зібрати фабрику та HTML-генератор, закрити JDBC-з'єднання й керувати кодом завершення. | `EventRentalModule`, `Injector`, `GuiceRentalRequestFactory`, `StaticHtmlGenerator`, `Connection`, `DemoApplication` |

## DemoData

| Відповідальності | Співпрацює з |
|---|---|
| Створити початковий тип LIGHT і три одиниці каталогу. | `InMemoryRentalRepository`, `Equipment`, `EquipmentItem` |

## DemoApplication

| Відповідальності | Співпрацює з |
|---|---|
| Підготувати набір у сховищі, координувати demo-сценарії та надрукувати результати; створити HTML після сценарію. | `RentalRequestFactory`, `PositionStorageService`, `StaticHtmlGenerator`, `Organizer`, `RentalManager`, `Installer`, `RentalRequestService`, `InMemoryRentalRepository` |

## ConsoleApplication

| Відповідальності | Співпрацює з |
|---|---|
| Підготувати набір у сховищі, надавати інтерактивне меню ролей і створювати заявки через обов'язкову фабрику. | `RentalRequestFactory`, `PositionStorageService`, `ConsoleInput`, `Organizer`, `RentalManager`, `Installer`, сервіси, `InMemoryRentalRepository` |

## ConsoleInput

| Відповідальності | Співпрацює з |
|---|---|
| Читати обрізані рядки та цілі числа з Scanner, повторюючи запит для некоректного числа. | `Scanner` |

## RentalParticipant

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати ID і ім'я учасника та надавати базовий опис ролі. | `Organizer`, `RentalManager`, `Installer` |

## Organizer

| Відповідальності | Співпрацює з |
|---|---|
| Створювати заявку, додавати позиції та делегувати перевірку доступності. | `RentalParticipant`, `RentalRequestService`, `AvailabilityService`, `Event`, `RentalRequest` |

## RentalManager

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти доступність, формувати комплект, реєструвати пошкодження та підтверджувати перевірку повернення. | `RentalParticipant`, `AvailabilityService`, `EquipmentSetService`, `DamageService`, `RentalRequest` |

## Installer

| Відповідальності | Співпрацює з |
|---|---|
| Починати монтаж, фіксувати його завершення та виконувати демонтаж. | `RentalParticipant`, `InstallationService`, `AvailabilityService`, `RentalRequest` |

## RentalRequest

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати дані заявки, позиції, комплект, звіти й результати перевірок; зберігати позицію до зміни пам'яті та делегувати перевірку переходів стану. | `Event`, `PositionStorageService`, `RequestPosition`, `EquipmentSet`, `DamageReport`, `ReturnInspection`, `RentalRequestState`, `WarehouseService` |

## Event

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати назву, місце та дату заходу й порівнювати події за цими значеннями. | `RentalRequest`, `LocalDate` |

## RequestItem

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати вибране обладнання, потрібну кількість і статус доступності позиції. | `Equipment`, `AvailabilityStatus`, `RequestPosition`, `InMemoryAvailabilityService` |

## RequestPosition

| Відповідальності | Співпрацює з |
|---|---|
| Представляти позицію заявки, наслідуючи дані й правила `RequestItem`. | `RequestItem`, `RentalRequest`, `Equipment` |

## Equipment

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати тип, назву, категорію та список конкретних одиниць обладнання. | `EquipmentItem`, `RequestItem`, `EquipmentRepository` |

## EquipmentItem

| Відповідальності | Співпрацює з |
|---|---|
| Зберігати ID, тип, стан, звіт пошкодження й ID заявки-резервувальника. | `Equipment`, `EquipmentItemStatus`, `DamageReport`, `EquipmentSet`, `WarehouseService` |

## EquipmentSet

| Відповідальності | Співпрацює з |
|---|---|
| Утримувати одиниці комплекту та унікальні результати перевірки; визначати повноту перевірки. | `RentalRequest`, `EquipmentItem`, `ReturnInspection` |

## DamageReport

| Відповідальності | Співпрацює з |
|---|---|
| Фіксувати UUID, заявку, пошкоджену одиницю, опис та час реєстрації. | `RentalRequest`, `EquipmentItem`, `DamageService` |

## ReturnInspection

| Відповідальності | Співпрацює з |
|---|---|
| Представляти результат перевірки конкретної одиниці та пов'язаний звіт про пошкодження. | `Result`, `DamageReport`, `EquipmentSet`, `RentalRequest` |

## Result

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати результати перевірки HEALTHY і DAMAGED. | `ReturnInspection` |

## RentalRequestStatus

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати п'ять станів життєвого циклу заявки без додаткових станів. | `RentalRequest`, `RentalRequestState` |

## EquipmentItemStatus

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати AVAILABLE, RESERVED, IN_USE і DAMAGED для одиниці обладнання. | `EquipmentItem`, `EquipmentSetService`, `InstallationService`, `DamageService` |

## AvailabilityStatus

| Відповідальності | Співпрацює з |
|---|---|
| Перелічувати повну, часткову або відсутню доступність позиції. | `RequestItem`, `InMemoryAvailabilityService` |

## IEquipmentAvailability

| Відповідальності | Співпрацює з |
|---|---|
| Визначати спільний контракт перевірки доступності заявки. | `AvailabilityService`, `Organizer`, `RentalManager`, `Installer` |

## AvailabilityService

| Відповідальності | Співпрацює з |
|---|---|
| Уточнювати контракт доступності для сервісного шару. | `IEquipmentAvailability`, `InMemoryAvailabilityService`, `EquipmentSetService` |

## InMemoryAvailabilityService

| Відповідальності | Співпрацює з |
|---|---|
| Підраховувати доступні одиниці для кожної позиції з урахуванням дати, стану та комплектів інших заявок. | `AvailabilityService`, `RentalRequestRepository`, `RentalRequest`, `RequestItem`, `EquipmentItem` |

## WarehouseService

| Відповідальності | Співпрацює з |
|---|---|
| Визначати кількість на складі й контрактно резервувати або звільняти одиницю. | `EquipmentItem`, `RentalRequest.reserveItems` |

## OperationResult

| Відповідальності | Співпрацює з |
|---|---|
| Повертати ознаку успіху та повідомлення операції через фабрики success/failure. | `Organizer`, `RentalManager`, `Installer`, сервіси, `DemoApplication`, `ConsoleApplication` |

## RentalRequestService

| Відповідальності | Співпрацює з |
|---|---|
| Створювати заявки через `RentalRequestFactory`, зберігати їх, додавати позиції з каталогу та шукати за UUID; розділяти помилки валідації й збереження. | `RentalRequestFactory`, `PositionStorageException`, `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Event`, `RequestPosition`, `OperationResult` |

## EquipmentSetService

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти доступність, формувати комплект без часткового резервування та завершувати повернення після повної перевірки. | `EquipmentRepository`, `RentalRequestRepository`, `AvailabilityService`, `EquipmentSet`, `RentalRequestState`, `OperationResult` |

## InstallationService

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти дозволені операції монтажу й демонтажу та оновлювати стан обладнання під час монтажу. | `RentalRequest`, `RentalRequestState`, `EquipmentItem`, `EquipmentItemStatus`, `OperationResult` |

## DamageService

| Відповідальності | Співпрацює з |
|---|---|
| Перевіряти одиницю комплекту й опис, створювати звіт пошкодження або результат справної перевірки. | `EquipmentRepository`, `RentalRequest`, `EquipmentSet`, `EquipmentItem`, `DamageReport`, `ReturnInspection`, `OperationResult` |

## RentalRequestRepository

| Відповідальності | Співпрацює з |
|---|---|
| Надавати контракт збереження, пошуку та переліку заявок. | `RentalRequest`, `InMemoryRentalRepository`, сервіси |

## EquipmentRepository

| Відповідальності | Співпрацює з |
|---|---|
| Надавати контракт пошуку типу, одиниці та повного каталогу. | `Equipment`, `EquipmentItem`, `InMemoryRentalRepository`, сервіси |

## InMemoryRentalRepository

| Відповідальності | Співпрацює з |
|---|---|
| Реалізувати обидва контракти репозиторію, утримуючи заявки й каталог у мапах пам'яті. | `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Equipment`, `EquipmentItem` |

## RentalRequestState

| Відповідальності | Співпрацює з |
|---|---|
| Визначати дозволені операції та переходи заявки у кожному стані. | `NewState`, `EquipmentSetReadyState`, `InstallationState`, `AwaitingInspectionState`, `CompletedState`, `RentalRequest` |

## NewState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти формування комплекту; відхиляти монтаж до комплектування. | `RentalRequestState`, `RentalRequest`, `EquipmentSetService` |

## EquipmentSetReadyState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти початок монтажу та переводити заявку в INSTALLATION_IN_PROGRESS. | `RentalRequestState`, `RentalRequest`, `InstallationState` |

## InstallationState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти одноразове завершення монтажу, а після нього — демонтаж до AWAITING_INSPECTION. | `RentalRequestState`, `RentalRequest`, `AwaitingInspectionState` |

## AwaitingInspectionState

| Відповідальності | Співпрацює з |
|---|---|
| Дозволяти реєстрацію пошкодження й завершення повернення після перевірок. | `RentalRequestState`, `RentalRequest`, `DamageService`, `EquipmentSetService`, `CompletedState` |

## CompletedState

| Відповідальності | Співпрацює з |
|---|---|
| Відхиляти повторне комплектування, монтаж, демонтаж, пошкодження та повернення завершеної заявки. | `RentalRequestState`, `RentalRequest` |

## EventRentalModule

| Відповідальності | Співпрацює з |
|---|---|
| Прив'язувати сховище до singleton SQLite-сервісу та надавати singleton JDBC-`Connection`. | `AbstractModule`, `PositionStorageService`, `SQLitePositionStorageService`, `Connection` |

## GuiceRentalRequestFactory

| Відповідальності | Співпрацює з |
|---|---|
| Передавати runtime-`Event` дочірньому Injector і отримувати `RentalRequest`. | `Injector`, `RentalRequest`, `RentalRequestFactory`, `Event` |

## PositionStorageService

| Відповідальності | Співпрацює з |
|---|---|
| Визначати підготовку набору, збереження й читання позицій без прив'язки до SQLite. | `RentalRequest`, `RequestPosition`, `RequestPositionRow` |

## RentalRequestFactory

| Відповідальності | Співпрацює з |
|---|---|
| Створювати `RentalRequest` для runtime-події без залежності сервісу від конкретного механізму DI. | `RentalRequestService`, `GuiceRentalRequestFactory`, `Event` |

## RequestPositionRow

| Відповідальності | Співпрацює з |
|---|---|
| Переносити п'ять збережених атрибутів позиції між сховищем і генератором HTML. | `PositionStorageService`, `SQLitePositionStorageService`, `StaticHtmlGenerator` |

## SQLitePositionStorageService

| Відповідальності | Співпрацює з |
|---|---|
| Створювати й очищати таблицю, виконувати параметризовані INSERT/SELECT та читати рядки. | `Connection`, `PositionStorageService`, `RequestPositionRow` |

## StaticHtmlGenerator

| Відповідальності | Співпрацює з |
|---|---|
| Читати рядки сховища, екранувати HTML-клітинки та записувати UTF-8 сторінку. | `PositionStorageService`, `RequestPositionRow` |

## PositionStorageException

| Відповідальності | Співпрацює з |
|---|---|
| Представляти помилки запису позиції, щоб сервіс заявки додавав префікс лише до помилок збереження. | `SQLitePositionStorageService`, `RentalRequestService` |

## AbstractModule

| Відповідальності | Співпрацює з |
|---|---|
| Надавати базовий контракт конфігурації та прив'язок Guice-модуля. | `EventRentalModule`, `Injector` |

## Injector

| Відповідальності | Співпрацює з |
|---|---|
| Створювати дочірній інжектор, надавати екземпляри та вирішувати залежності об'єктів. | `Main`, `EventRentalModule`, `GuiceRentalRequestFactory`, `RentalRequest` |

## Connection

| Відповідальності | Співпрацює з |
|---|---|
| Надавати спільне JDBC-з'єднання для SQLite-операцій і закриватися після завершення застосунку. | `EventRentalModule`, `SQLitePositionStorageService`, `Main` |
