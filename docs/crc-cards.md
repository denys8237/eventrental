# CRC-картки класів EventRental

Картки описують усі типи з `src/com/eventrental/`. Відповідальності та співпраця синхронізовані з аркушем `CRC Cards` у `crc.xlsx`.

## Main

| Відповідальності | Співпрацює з |
|---|---|
| Створити in-memory репозиторій, ініціалізувати demo-дані та запустити сценарій. | `InMemoryRentalRepository`, `DemoData`, `DemoApplication` |

## DemoData

| Відповідальності | Співпрацює з |
|---|---|
| Створити початковий тип LIGHT і три одиниці каталогу. | `InMemoryRentalRepository`, `Equipment`, `EquipmentItem` |

## DemoApplication

| Відповідальності | Співпрацює з |
|---|---|
| Координувати чотири demo-сценарії, окрему відмову переходу та друк OperationResult. | `Organizer`, `RentalManager`, `Installer`, `RentalRequestService`, `AvailabilityService`, `EquipmentSetService`, `InstallationService`, `DamageService`, `InMemoryRentalRepository` |

## ConsoleApplication

| Відповідальності | Співпрацює з |
|---|---|
| Надавати інтерактивне меню ролей, приймати команди й викликати рольові операції. | `ConsoleInput`, `Organizer`, `RentalManager`, `Installer`, сервіси, `InMemoryRentalRepository` |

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
| Зберігати дані заявки, позиції, комплект, звіти й результати перевірок; делегувати перевірку дозволених переходів своєму стану. | `Event`, `RequestPosition`, `EquipmentSet`, `DamageReport`, `ReturnInspection`, `RentalRequestState`, `WarehouseService` |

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
| Створювати й зберігати заявки, додавати позиції з каталогу та шукати заявку за UUID. | `RentalRequestRepository`, `EquipmentRepository`, `RentalRequest`, `Event`, `RequestPosition`, `OperationResult` |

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
