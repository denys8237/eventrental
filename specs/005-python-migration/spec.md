# Специфікація функції: Перенесення EventRental з Java на Python

**Feature Branch**: `individual`

**Створено**: `2026-12-15`

**Статус**: Чернетка

**Вхідні дані**: Перенести навчальний проєкт «EventRental» для предметної області «Прокат обладнання для заходів» з Java на Python. Нова версія має зберегти поведінку останньої виконаної задачі `004-event-rental-web-mvc`, перенести Java-код в архівну теку `legacy-java` і перевірятися автоматизованими тестами.

## Clarifications

### Сесія 2026-12-15

- Остання виконана задача: `004-event-rental-web-mvc`; усі вимоги попередніх задач `001-event-rental-system`, `002-event-rental-prototype` і `003-maven-guice-sqlite` зберігаються за посиланнями на відповідні специфікації.
- Джерелом фактичної Java-поведінки є поточний код у теці `legacy-java` після перенесення; документація й специфікації є поточним описом, але при розбіжностях переважає код.
- Гілка вже є `individual`; нову гілку створювати не потрібно.
- Нові предметні класи, таблиці, маршрути, поля даних і правила перевірки не вводяться.
- Java-база `target/eventrental.db` автоматично не переноситься: Python-версія створює у `data/` нову БД тієї самої схеми таблиці `request_positions`; ручне копіювання файлу може бути описане в `README.md`, але міграційні функції не додаються.
- Створення таблиці `request_positions` належить Python-класу-сервісу сховища у методі, аналогічному Java `prepareCurrentDataSet`: таблиця створюється лише якщо її немає, а наявні рядки не видаляються.
- Автоматизовані тестові сценарії БД і HTTP ПОВИННІ використовувати тимчасові ізольовані SQLite-файли або підставні сховища; постійна БД застосунку не є тестовим фікстуром.
- Початковий запуск не додає типовий набір позицій у БД: створюється одна заявка з новим UUID для події «Корпоративна конференція» на сьогодні + 30 днів, а нульовий або раніше збережений набір рядків читається без примусового очищення.

## Сценарії користувача та тестування *(обов'язково)*

### User Story 1 - Збереження Java-поведінки в новій реалізації (Priority: P1)

Користувач запускає Python-версію на порту `8080` і отримує ту саму сторінку перегляду, додавання, виправлення й видалення позицій заявки, що й Java-версія після задачі 004.

**Чому цей приоритет**: Перенесення повинне зберігати предметну й HTTP-поведінку, а не змінювати функціональність.

**Незалежна перевірка**: Запустити Python-застосунок, виконати автоматизовані перевірки чотирьох маршрутів і порівняти HTTP-коди, JSON-поля й українські повідомлення з Java-кодом.

**Сценарії прийняття**:

1. **Given** Java-проєкт розміщено в `legacy-java` без змін, **When** користувач запускає Python-застосунок, **Then** доступна сторінка та маршрути останньої Java-версії на порту `8080`.
2. **Given** у SQLite є поточні позиції заявки, **When** користувач читає або змінює дані, **Then** успіхи, відмови та змінений стан узгоджені з поведінкою Java-коду та описом `004-event-rental-web-mvc`.

---

### User Story 2 - Перевірка правил і відсутність побічних змін (Priority: P1)

Кожне порушення правила R1-R7 відмовляє операцію і не змінює базу даних або колекцію позицій моделі.

**Чому цей приоритет**: Перенесення не може тихо змінювати дані або правила предметної області.

**Незалежна перевірка**: Для кожного правила виконати окремий тест моделі й перевірити стан сховища до й після відмови.

**Сценарії прийняття**:

1. **Given** позиція порушує правило перевірки даних, **When** викликається відповідна операція моделі, **Then** повертається доменна відмова, база й колекція не змінюються.
2. **Given** у сховищі немає файлу БД або тест використовує підставне сховище, **When** запускаються тести, **Then** всі предметні й сервісні перевірки виконуються без фактичного SQLite.

---

### User Story 3 - Тестування маршруту й заміни Java-інфраструктури (Priority: P2)

Розробник запускає весь набор тестів однією командою й перевіряє успішні й відмовні HTTP-відповіді кожного маршруту, а також роботу класу-сервісу з підставною реалізацією інтерфейсу.

**Чому цей приоритет**: Автоматизоване покриття захищає перенесені контракти та дозволяє перевіряти бізнес-логіку незалежно від SQLite.

**Незалежна перевірка**: Запустити єдину команду тестів і отримати успішне завершення за відсутності попередньо створеного файлу БД.

**Сценарії прийняття**:

1. **Given** переданий новий чистий робочий каталог або видалений `data/*.db`, **When** запускаються тести, **Then** тестова БД створюється лише у тимчасових тестових ресурсах або підставляється сервісом.
2. **Given** маршрут виконує успіх або предметну відмову, **When** тест відправляє HTTP-запит, **Then** перевіряються точний код стану й українське поле `message`.

### Крайові випадки

- `src/` і наявний `pom.xml` перенесені в `legacy-java` повністю й надалі не редагуються.
- Папка `target` замінюється файлом БД у `data/`, який беззмінно зберігатиметься у `.gitignore`.
- Статичні файли сторінки перенесені з Java-проєкту без змін; при розбіжності відповіді сервера зі сторінкою виправляється сервер, а не сторінка.
- Порт `8080` зайнятий: застосунок має українське повідомлення й завершується з кодом `1`.
- Некоректне або відсутнє JSON-тіло й не-об'єкт повертають HTTP 400 із українським повідомленням.
- Помилка сховища не змінює дані або колекцію й повертає HTTP 500 із загальним українським повідомленням.
- Якщо Java-код однозначно не дозволяє визначити конкретну поведінку, уточнення має бути позначене окремим питанням розробнику перед зміною предметної поведінки; у поточній постановці однозначної неоднозначності немає.

### Точний контракт українських повідомлень Java-джерела

Усі повідомлення нижче мають бути перенесені дослівно з класів `RentalRequest`,
`RentalRequestResult`, `EventRentalWebView` та `Main`; Python-версія не змінює формулювання.

- R1 для порожнього `equipmentCode`: `Поле equipmentCode є обов'язковим і має містити текст.`
- R1 для порожнього `equipmentName`: `Поле equipmentName є обов'язковим і має містити текст.`
- R2: `Поле requestedQuantity має бути цілим числом від 1 до 100.`
- R3: `Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE.`
- R4: `Код обладнання <code> уже використано в заявці.`
- R5: `Код обладнання <code> у тілі має відповідати коду <pathCode> у шляху.`
- R6: `Зміну позицій можна виконувати лише у стані NEW.`
- R7 для відсутнього коду: `Позицію з кодом обладнання <equipmentCode> не знайдено.`
- Успішне читання: JSON `{ "positions": [...] }`, окреме поле `message` відсутнє.
- Успішне POST: `Позицію додано.`
- Успішне PUT: `Позицію виправлено.`
- Успішне DELETE: `Позицію видалено.`
- Відмова читання сховища: `Не вдалося прочитати дані.`
- Відмова зміни сховища: `Не вдалося змінити дані.`
- Некоректне JSON-тіло або не-об'єкт: `Некоректне JSON-тіло запиту.`
- Неочікувана помилка сервера: `Сталася неочікувана помилка сервера.`
- Успішний запуск: `Вебсервер запущено: http://localhost:8080/`
- Зайнятий порт: повний рядок виводу `ВІДМОВА: Порт 8080 зайнятий.` і код завершення `1`.

## Вимоги *(обов'язково)*

### Функціональні вимоги

- **FR-001**: Проєкт ПОВИНЕН залишатися у поточній гілці `individual`, а нову гілку git створювати не треба.
- **FR-002**: Нова специфікація ПОВИННА посилатися на виконані задачі й вимоги замість повторного переписування; номер останньої задачі ПОВИНЕН бути `004`.
- **FR-003**: Тека `src` і файл `pom.xml`, якщо він є, ПОВИННІ бути перенесені до `legacy-java` без зміни вмісту й надалі вважатися тільки джерелом поведінки для читання.
- **FR-004**: Поведінка ПОВИННА залишатися такою, як у Java-коді останньої виконаної задачі: предметні сутності, правила R1-R7, MVC-поведінка, JSON-контракти й маршрути описані в `specs/004-event-rental-web-mvc/spec.md`.
- **FR-005**: Для розбіжностей документи ПОВИННІ перевірятися в такому порядку: Java-код у `legacy-java`, поточна специфікація задачі, папка `docs/`; неоднозначна поведінка ПОВИННА бути позначена для уточнення розробником.
- **FR-006**: Імена класів предметної області ПОВИННІ зберігатися; імена методів, атрибутів і файлів ПОВИННІ відповідати Python-конвенціям, а українські повідомлення ПОВИННІ залишатися без змін.
- **FR-007**: Немає ПОВИННО бути нових предметних класів, таблиць, маршрутів, полів даних і правил перевірки порівняно з Java-версією.
- **FR-008**: Дані ПОВИННІ зберігатися в SQLite-файлі в теці `data/`; файл БД ПОВИНЕН бути в `.gitignore`, замінюючи поведінку колишнього каталогу `target`.
- **FR-008a**: Python-версія ПОВИННА створювати нову БД у `data/` за схемою таблиці `request_positions` Java-версії й НЕ ПОВИННА автоматично читати або переносити `target/eventrental.db`. У `README.md` МОЖНА описати ручне копіювання сумісного SQLite-файлу.
- **FR-008b**: Клас-сервіс SQLite ПОВИНЕН створювати таблицю `request_positions`, якщо її немає, і НЕ ПОВИНЕН видаляти наявні рядки під час підготовки сховища.
- **FR-008c**: Тестові SQLite-БД ПОВИННІ бути тимчасовими й ізольованими або замінені підставним сховищем; тестовий набір ПОВИНЕН працювати без попередньо створеного файлу БД застосунку.
- **FR-009**: Вебсервер ПОВИНЕН працювати на порту `8080` та використовувати той самий набір маршрутів і статичні ресурси сторінки Java-версії.
- **FR-010**: Замінені Java-технології ПОВИННІ використовувати лише еквіваленти, дозволені конституцією: `uv`, `dependency-injector` лише за потреби складного графа, FastAPI, Uvicorn, `sqlite3` і `pytest`.
- **FR-011**: MVC-архітектура ПОВИННА зберігатися: модель перевіряє предметні правила й не повертає HTTP-коди; контролер не перевіряє предметні правила й не містить SQL; вигляд перетворює доменні результати на HTTP-коди й JSON.
- **FR-012**: Описані в Java-версії інтерфейси ПОВИННІ зберігатися як Python-абстракції для підстановки в тестах; конкретні реалізації ПОВИННІ прив'язуватися в композиційному корені.
- **FR-013**: `main` або композиційний корінь ПОВИНЕН створювати заявку, модель, контролер, вигляд і FastAPI-реалізацію вебсервера та запускати Uvicorn на порту `8080`.
- **FR-014**: Для кожного правила R1-R7 ПОВИНЕН існувати тест відмови моделі, який перевіряє незмінені БД і колекцію.
- **FR-015**: Для кожного консольного сценарію ПОВИНЕН існувати тест із підготовленим введенням і перевіркою українських повідомлень; у поточній версії консольних сценаріїв зміни даних немає.
- **FR-016**: Для кожного маршруту ПОВИННІ існувати тест успішного запиту та тест відмови з перевіркою коду стану й релевантного українського повідомлення.
- **FR-017**: Якщо клас предметної області має сервісний інтерфейс, ПОВИНЕН існувати тест його класу-цілі з підставною реалізацією без SQLite.
- **FR-018**: Усі тести ПОВИННІ запускатися однією командою й не залежати від попереднього існування файла БД.
- **FR-019**: `README.md` ПОВИНЕН містити команди встановлення залежностей, запуску й тестів для Python і збережені розділи про адресу, маршрути, правила, стиль та архітектуру, узгоджені з новим кодом.
- **FR-020**: Після реалізації наявні діаграми в `docs/` ПОВИННІ бути актуалізовані за кодом Python із збереженням нотації; CRC-картки ПОВИННІ бути записані у `docs/crc.md` у форматі таблиці «клас - обов'язки - співвиконавці».
- **FR-021**: Файли `docs/crc.xlsx` і `docs/usecase.puml` ПОВИННІ залишитися незмінними.

### Джерела чинних вимог

- Повна предметна поведінка останніх і попередніх задач: `specs/004-event-rental-web-mvc/spec.md`, `specs/003-maven-guice-sqlite/spec.md`, `specs/002-event-rental-prototype/spec.md`, `specs/001-event-rental-system/spec.md`.
- UML і опис архітектури: `docs/class.mmd`, `docs/sequence.mmd`, `docs/state.mmd`, `docs/component.puml`, `docs/use-case-diagram.md`, `docs/state-diagram.md`, `docs/sequence-diagram.md`, `docs/class-diagram.md`, `docs/crc-cards.md`.
- Поточна фактична поведінка після перенесення Java-коду: клас/метод/маршрут у `legacy-java/src`, конфігурація у `legacy-java/pom.xml`.

### Таблиця відповідності поведінки

| Поведінка в Java-версії | Реалізація в новому Python-коді | Перевірка |
|---|---|---|
| `Event` перевіряє назву, місце та майбутню дату заходу. | `model/event.py:Event` з атрибутами `name`, `location`, `event_date`; типова дата обчислюється при створенні. | `tests/unit/test_legacy_domain.py`; перевірки конструктора у тестах заявки. |
| `RentalRequest` містить позиції, пошкодження, огляди, комплект, статус і поведінку CRUD/state. | `model/rental_request.py:RentalRequest`, синхронізований lock для атомарного R4 і snake_case методи. | `tests/unit/test_rental_request_rules.py`, `test_legacy_web_contracts.py`, `test_legacy_domain.py`. |
| `RequestPosition` є позицією заявки з доступністю та сирими значеннями HTTP до валідації. | `model/request_position.py:RequestPosition`; підтримує валідовану позицію обладнання і необроблені значення запиту. | `tests/unit/test_legacy_domain.py`, `tests/unit/test_rental_request_rules.py`. |
| `RequestItem` перевіряє наявність обладнання та кількість не менше одного. | `model/request_item.py:RequestItem`. | `tests/unit/test_legacy_domain.py::test_request_position_validation_and_raw_values`. |
| `Equipment` містить ідентифікатор, назву, категорію та одиниці обладнання. | `model/equipment.py:Equipment`, `add_item()` прив'язує одиницю до типу. | `tests/unit/test_legacy_domain.py`. |
| `EquipmentItem` зберігає ID, статус, обладнання, звіт і призначену заявку. | `model/equipment_item.py:EquipmentItem`. | `tests/unit/test_legacy_domain.py::test_availability_and_set_forming_success_and_rejections`; `test_damage_inspection_and_return_lifecycle`. |
| `EquipmentItemStatus` задає AVAILABLE, RESERVED, IN_USE і DAMAGED. | `model/equipment_item_status.py:EquipmentItemStatus`. | `tests/unit/test_legacy_domain.py`. |
| `EquipmentSet` резервує конкретні одиниці та відстежує унікальні перевірки повернення. | `model/equipment_set.py:EquipmentSet`. | `tests/unit/test_legacy_domain.py`. |
| `RentalParticipant` надає спільні ID/ім'я й опис ролі. | `model/rental_participant.py:RentalParticipant` як ABC. | `tests/unit/test_legacy_domain.py::test_rental_request_service_roles_and_factory`. |
| `RentalRequestStatus` задає п'ять життєвих статусів заявки. | `model/rental_request_status.py:RentalRequestStatus`. | `tests/unit/test_legacy_domain.py`; `tests/unit/test_rental_request_rules.py`. |
| `DamageReport` перевіряє заявку, одиницю та непорожній опис пошкодження. | `model/damage_report.py:DamageReport`, часовий атрибут `reported_at`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`. |
| `ReturnInspection` перевіряє відповідність результату наявності звіту про пошкодження. | `model/return_inspection.py:ReturnInspection`, enum `InspectionResult` і псевдонім `Result`. | `tests/unit/test_legacy_domain.py::test_return_inspection_validation_and_set_membership`. |
| `AvailabilityStatus` визначає доступність позиції заявки. | `model/availability_status.py:AvailabilityStatus`. | `tests/unit/test_legacy_domain.py`; `tests/unit/test_rental_request_rules.py`. |
| `RentalRequestResult` передає типізований результат і повідомлення CRUD. | `model/rental_request_result.py:RentalRequestResult` і `ResultKind`. | `tests/unit/test_legacy_web_contracts.py`; `tests/contract/test_event_rental_migration_api.py`. |
| `RequestPositionRow` — п'ять нейтральних полів рядка збереження. | `service/position_storage.py:RequestPositionRow`. | `tests/support/fake_position_storage_service.py`; SQLite integration assertions. |
| `PositionStorageException` зберігає помилки persistence як предметно-нейтральний виняток. | `service/position_storage.py:PositionStorageException`. | `tests/unit/test_legacy_web_contracts.py`; `tests/contract/test_event_rental_migration_api.py`. |
| `PositionStorageService` визначає підготовку, читання й CRUD сховища. | `service/position_storage.py:PositionStorageService` (`Protocol`). | `tests/support/fake_position_storage_service.py`; ізольовані SQLite-тести. |
| `SQLitePositionStorageService` реалізує schema, SQL і CRUD через `sqlite3`. | `service/sqlite_position_storage.py:SQLitePositionStorageService`; Python-еквівалент одного JDBC-сервісу. | `tests/unit/test_legacy_web_contracts.py::test_sqlite_schema_constraints_crud_and_prepare_preserves_data`; API-тести з `tmp_path`. |
| `EquipmentRepository` шукає типи, одиниці та повний каталог. | `repository/equipment_repository.py:EquipmentRepository` (`Protocol`). | `tests/unit/test_legacy_domain.py`. |
| `RentalRequestRepository` зберігає й шукає заявки. | `repository/rental_request_repository.py:RentalRequestRepository` (`Protocol`). | `tests/unit/test_legacy_domain.py`. |
| `InMemoryRentalRepository` реалізує обидва репозиторії для навчальних сценаріїв. | `repository/in_memory_rental_repository.py:InMemoryRentalRepository`. | `tests/unit/test_legacy_domain.py`. |
| `IEquipmentAvailability` визначає підрахунок доступності для заявки. | `service/interfaces.py:IEquipmentAvailability` (`Protocol`). | `tests/unit/test_legacy_domain.py`. |
| `AvailabilityService` зберігає контракт спеціалізованої перевірки доступності. | `service/availability_service.py:AvailabilityService`. | `tests/unit/test_legacy_domain.py`. |
| `InMemoryAvailabilityService` рахує доступні одиниці з урахуванням дат і резервів. | `service/in_memory_availability_service.py:InMemoryAvailabilityService`. | `tests/unit/test_legacy_domain.py::test_availability_respects_same_day_reservations`. |
| `EquipmentSetService` перевіряє достатність каталогу, створює комплект і завершує повернення. | `service/equipment_set_service.py:EquipmentSetService`. | `tests/unit/test_legacy_domain.py::test_availability_and_set_forming_success_and_rejections`; `test_damage_inspection_and_return_lifecycle`. |
| `DamageService` реєструє унікальне пошкодження або здоровий огляд одиниці. | `service/damage_service.py:DamageService`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`. |
| `InstallationService` виконує переходи монтажу й демонтажу. | `service/installation_service.py:InstallationService`. | `tests/unit/test_legacy_domain.py::test_state_transitions_and_installation_failure`; `test_damage_inspection_and_return_lifecycle`. |
| `OperationResult` повертає success/message для сервісних операцій. | `service/operation_result.py:OperationResult`, фабрики `success()`/`failure()` і `is_success()`. | `tests/unit/test_legacy_domain.py`. |
| `RentalRequestFactory` створює заявки для сервісів. | `service/rental_request_factory.py:RentalRequestFactory` (`Protocol`); зв'язки реалізуються `main.py` композиційним коренем, не Guice. | `tests/unit/test_legacy_domain.py`; composition-root test у `tests/contract/test_event_rental_migration_api.py`. |
| `RentalRequestService` створює/шукає заявки й додає позиції каталогу з тими самими відмовами. | `service/rental_request_service.py:RentalRequestService`. | `tests/unit/test_legacy_domain.py::test_rental_request_service_roles_and_factory`. |
| `WarehouseService` надає контракт доступності, резервування та звільнення одиниці. | `service/interfaces.py:WarehouseService` (`Protocol`). | Статична перевірка типу/контракту та lifecycle-тести домену. |
| `Installer` надає операції монтажу та доступності. | `role/installer.py:Installer`. | `tests/unit/test_legacy_domain.py::test_rental_request_service_roles_and_factory`; lifecycle-тести. |
| `Organizer` створює заявки, додає позиції та перевіряє доступність. | `role/organizer.py:Organizer`. | `tests/unit/test_legacy_domain.py::test_rental_request_service_roles_and_factory`. |
| `RentalManager` формує комплекти, реєструє пошкодження й завершує повернення. | `role/rental_manager.py:RentalManager`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`; рольові тести. |
| `RentalRequestState` визначає дозволи та переходи State pattern. | `state/rental_request_state.py:RentalRequestState`. | `tests/unit/test_legacy_domain.py::test_state_transitions_and_installation_failure`. |
| `NewState` дозволяє комплектування, але забороняє монтаж і наступні операції. | `state/new_state.py:NewState`. | `tests/unit/test_legacy_domain.py::test_state_transitions_and_installation_failure`. |
| `EquipmentSetReadyState` дозволяє лише початок монтажу та перемикає статус заявки. | `state/equipment_set_ready_state.py:EquipmentSetReadyState`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`. |
| `InstallationState` відстежує завершення монтажу перед демонтажем. | `state/installation_state.py:InstallationState`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`. |
| `AwaitingInspectionState` дозволяє огляд/пошкодження і завершення повернення. | `state/awaiting_inspection_state.py:AwaitingInspectionState`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`. |
| `CompletedState` забороняє наступні операції заявки. | `state/completed_state.py:CompletedState`. | `tests/unit/test_legacy_domain.py::test_damage_inspection_and_return_lifecycle`. |
| `EventRentalWebResponse` — нейтральний HTTP status/data до адаптера фреймворку. | `view/event_rental_web_response.py:EventRentalWebResponse`; iterable для сумісного розпакування відповіді MVC. | `tests/unit/test_legacy_web_contracts.py::test_web_view_responses_keep_legacy_http_mapping`. |
| `EventRentalWebView` відображає доменні результати в український HTTP/JSON-контракт. | `view/event_rental_web_view.py:EventRentalWebView`. | `tests/unit/test_legacy_web_contracts.py`; HTTP contract-тести. |
| `EventRentalController` передає розібрані значення моделі без SQL і предметних правил. | `controller/event_rental_controller.py:EventRentalController`. | `tests/unit/test_legacy_web_contracts.py::test_controller_passes_raw_values_to_model_and_handles_put_path`. |
| `EventRentalWebServer` та `JavalinEventRentalWebServer` — контракт і Java-адаптер HTTP. | Python `web/web_server.py:EventRentalWebServer` і `web/fastapi_event_rental_web_server.py:FastAPIEventRentalWebServer`; Javalin замінено FastAPI без зміни маршрутів. | `tests/contract/test_event_rental_api.py`; `test_event_rental_migration_api.py`. |
| `EventRentalModule` і `GuiceRentalRequestFactory` керували DI-зв'язками та runtime-створенням заявки. | Заміна без Java/Guice-класів: композиційний корінь — функції `create_app()` і `run()` у `src/eventrental/main.py`, які створюють SQLite, модель, MVC та FastAPI-застосунок. | `tests/contract/test_event_rental_migration_api.py::test_composition_root_uses_isolated_sqlite_storage`. |
| Правила R1-R7 і GET/POST/PUT/DELETE мають зберегти порядок, коди, повідомлення та незмінність стану після відмови. | Модель і FastAPI-адаптер зберігають чинний порядок перевірок; storage помилки повертаються як HTTP 500. | `tests/unit/test_rental_request_rules.py`, `tests/unit/test_legacy_web_contracts.py`, `tests/contract/test_event_rental_migration_api.py`. |

### Виявлені розбіжності документації й коду

- Специфікація задачі `003-maven-guice-sqlite` наказує очищувати таблицю `request_positions` на початку кожного запуску. Остання задачі `004-event-rental-web-mvc`, однак, чітко уточнює, що `prepareCurrentDataSet` лише створює таблицю й не видаляє рядки, а Java-код у `SQLitePositionStorageService.prepareCurrentDataSet()` не містить `DELETE`. Джерелом переносимої поведінки є Java-код і уточнення задачі 004: дані зберігаються між запусками.
- Специфікація задачі `003-maven-guice-sqlite` описує статичну HTML-сторінку у `target`, але задача 004 замінює цю поведінку локальним сервером і жорстко задає порт `8080`, інтерфейс API та статичні ресурсы вмісту. Для перенесення переважає задача 004 і поточний код вебсервера.

### Ключові сутності *(обов'язково)*

- **RentalRequest**: заявка з UUID, подією, станом `NEW` та колекцією `RequestPosition`; перевіряє правила перенесення й узгоджує зміни зі сховищем.
- **RequestPosition**: позиція заявки з кодом, назвою, кількістю та статусом доступності.
- **PositionStorageService**: абстракція читання й CRUD-сховища позицій.
- **SQLitePositionStorageService**: єдина Python-реалізація SQL через стандартний `sqlite3`.
- **EventRentalController**: передає розібрані HTTP-дані моделі та доменні результати вигляду.
- **EventRentalWebView**: перетворює доменні результати у статус HTTP і JSON.
- **EventRentalWebServer**: абстракція запуску й зупинки локального вебсервера.
- **FastAPI**-реалізація вебсервера: оголошує маршрути й віддає статичні ресурси без предметної логіки.

## Критерії успіху *(обов'язково)*

### Вимірювані результати

- **SC-001**: Після запуску сторінка доступна на `http://localhost:8080/` і основні операції відповідають Java-контрактам у 100% автоматизованих перевірок.
- **SC-002**: Усі правила R1-R7 мають окремі тестові відмови; тестова перевірка підтверджує незмінені дані і колекцію.
- **SC-003**: Усі чотири маршрути мають окремий успішний тест і окремі тестові відмови з очікуваними кодами стану.
- **SC-004**: Набір тестів запускається однією командою, проходить без попередньо створеного файла БД застосунку й використовує тимчасову БД або підставне сховище для кожної перевірки даних.
- **SC-005**: Клас цілого зв'язку/інтерфейсне втягнення перевіряється підставною реалізацією без фактичного SQLite.
- **SC-006**: Java-код у `legacy-java` не змінюється під час перенесення; перевірка git або контрольна сума підтверджує збереження вихідних файлів.
- **SC-007**: Діаграми й CRC-документація узгоджені зі структурою Python-коду; `docs/crc.xlsx` і `docs/usecase.puml` незмінні.

## Припущення

- Java-код у поточній версії є остаточним джерелом фактичної поведінки після успішного перенесення до `legacy-java`.
- Одна заявка з UUID існує під час роботи застосунку; технічний `rental_request_id` не змінює межі CRUD-операцій позицій.
- Початковий стан містить заявку для заходу «Корпоративна конференція» із датою сьогодні + 30 днів у стані `NEW`.
- Початковий запуск не створює типові позиції; збережені рядки лишаються, а порожня БД лишається порожньою до першої операції POST.
- Дані вводяться і змінюються лише через вебсторінку; консольних сценаріїв зміни даних немає.
- Python-версія створює у `data/` нову БД тієї самої схеми таблиці `request_positions`; Java-файл `target/eventrental.db` не переноситься автоматично. Точну назву Python-файлу визначає план/реалізація.
- Відсутні або розходження з Java-кодом не визначені однозначно не додаються до специфікації як припущення; вони очікують уточнення розробником перед зміною предметної поведінки.
