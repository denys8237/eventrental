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
| `Event`: назва, місце, майбутня дата заходу (`docs/crc-cards.md`) | `src/eventrental/model/event.py` | `tests/unit/test_rental_request.py` |
| `RentalRequest`: заявка: позиції, R1-R7, CRUD через сховище, стан (`specs/004-event-rental-web-mvc/spec.md`) | `src/eventrental/model/rental_request.py` | `tests/unit/test_rental_request.py`, `tests/unit/test_validation_rules.py` |
| `RequestItem`: позиція з обладнанням і кількістю не менше 1 (`docs/crc-cards.md`) | `src/eventrental/model/request_item.py` | `tests/unit/test_request_position.py` |
| `RequestPosition`: нащадок RequestItem; `fromRequestValues` без перевірки (`specs/004-event-rental-web-mvc/spec.md`) | `src/eventrental/model/request_position.py` (`from_request_values`) | `tests/unit/test_request_position.py` |
| `Equipment`: тип обладнання й одиниці (`docs/crc-cards.md`) | `src/eventrental/model/equipment.py` | `tests/unit/test_availability_service.py` |
| `EquipmentItem`: конкретна одиниця, стан, резерв (`docs/crc-cards.md`) | `src/eventrental/model/equipment_item.py` | `tests/unit/test_equipment_set_service.py` |
| `EquipmentItemStatus`: AVAILABLE, RESERVED, IN_USE, DAMAGED (`docs/state.mmd`) | `src/eventrental/model/equipment_item_status.py` (`StrEnum`) | `tests/integration/test_event_rental_integration.py` |
| `EquipmentSet`: комплект одиниць і перевірки повернення (`docs/crc-cards.md`) | `src/eventrental/model/equipment_set.py` | `tests/unit/test_equipment_set_service.py`, `tests/unit/test_damage_service.py` |
| `DamageReport`: звіт про пошкодження (`docs/crc-cards.md`) | `src/eventrental/model/damage_report.py` | `tests/unit/test_damage_service.py` |
| `ReturnInspection`: результат огляду одиниці, вкладений enum `Result` (`docs/crc-cards.md`) | `src/eventrental/model/return_inspection.py` (вкладений `Result`) | `tests/unit/test_damage_service.py` |
| `RentalParticipant`: абстрактний учасник, перевантажений опис (`docs/crc-cards.md`) | `src/eventrental/model/rental_participant.py` (ABC; `get_participant_description(include_name=None)` замінює перевантаження) | `tests/integration/test_event_rental_integration.py` |
| `RentalRequestStatus`: п'ять станів заявки (`docs/state.mmd`) | `src/eventrental/model/rental_request_status.py` (`StrEnum`, `str()` дає `NEW` як `name()` у Java) | `tests/unit/test_rental_request_state.py` |
| `AvailabilityStatus`: стан доступності позиції (`docs/crc-cards.md`) | `src/eventrental/model/availability_status.py` (`StrEnum`) | `tests/unit/test_validation_rules.py` |
| `RentalRequestResult`: вид результату `Kind` і повідомлення (`specs/004-event-rental-web-mvc/spec.md`) | `src/eventrental/model/rental_request_result.py` (вкладений `Kind`, сталі результати) | `tests/unit/test_event_rental_web_view.py` |
| `EquipmentRepository / RentalRequestRepository`: контракти сховищ (`docs/crc-cards.md`) | `src/eventrental/repository/*.py` (ABC; `Optional` замінено на `None`) | `tests/integration/test_event_rental_integration.py` |
| `InMemoryRentalRepository`: реалізація обох репозиторіїв у пам'яті | `src/eventrental/repository/in_memory_rental_repository.py` | `tests/unit/test_equipment_set_service.py` |
| `Organizer / RentalManager / Installer`: ролі учасників (`docs/use-case-diagram.md`) | `src/eventrental/role/*.py` (нащадки `RentalParticipant` та `IEquipmentAvailability`) | `tests/integration/test_event_rental_integration.py::test_full_scenario_with_roles` |
| `IEquipmentAvailability / AvailabilityService`: контракт доступності | `src/eventrental/service/i_equipment_availability.py,` service/availability_service.py (ABC) | `tests/unit/test_availability_service.py` |
| `InMemoryAvailabilityService`: доступність одиниць на дату заявки | `src/eventrental/service/in_memory_availability_service.py` | `tests/unit/test_availability_service.py` |
| `EquipmentSetService`: формування комплекту й підтвердження повернення | `src/eventrental/service/equipment_set_service.py` | `tests/unit/test_equipment_set_service.py` |
| `DamageService`: реєстрація пошкодження й огляду | `src/eventrental/service/damage_service.py` | `tests/unit/test_damage_service.py` |
| `InstallationService`: монтаж, завершення монтажу, демонтаж | `src/eventrental/service/installation_service.py` | `tests/unit/test_rental_request_state.py`, `tests/unit/test_damage_service.py` |
| `RentalRequestService`: створення заявки й додавання позиції каталогу | `src/eventrental/service/rental_request_service.py` | `tests/integration/test_event_rental_integration.py` |
| `OperationResult`: успіх/відмова сервісної операції | `src/eventrental/service/operation_result.py` | `tests/unit/test_damage_service.py` |
| `RentalRequestFactory`: контракт створення заявки | `src/eventrental/service/rental_request_factory.py` (ABC) | `tests/integration/test_module_factory_integration.py` |
| `WarehouseService`: контракт складу (без реалізації, як у Java) | `src/eventrental/service/warehouse_service.py` (ABC) | ручна перевірка: `docs/class.mmd`, `tests/contract/test_documentation_contract.py` |
| `PositionStorageService / RequestPositionRow / PositionStorageException`: контракт сховища, рядок, виняток (`specs/003-maven-guice-sqlite/spec.md`) | `src/eventrental/service/position_storage_service.py` (ABC), request_position_row.py (`dataclass`), position_storage_exception.py | `tests/unit/test_rental_request.py з `tests/support/fake_position_storage_service.py` (без SQLite)` |
| `RentalRequestState та NewState, EquipmentSetReadyState, InstallationState, AwaitingInspectionState, CompletedState`: патерн «Стан» (`docs/state.mmd`) | `src/eventrental/state/*.py` (ABC; `IllegalStateException` → `RuntimeError`, `UnsupportedOperationException` → `NotImplementedError`) | `tests/unit/test_rental_request_state.py`, `tests/unit/test_damage_service.py` |
| `SQLitePositionStorageService`: єдиний SQL через JDBC, `CREATE TABLE IF NOT EXISTS` без `DELETE` (`specs/004-event-rental-web-mvc/spec.md`) | `src/eventrental/persistence/sqlite_position_storage_service.py:` модуль `sqlite3` замість JDBC/sqlite-jdbc | `tests/integration/test_sqlite_position_storage_integration.py`, `tests/integration/test_rental_request_concurrency.py` |
| `EventRentalController`: передає сирі значення моделі (`specs/004-event-rental-web-mvc/spec.md`) | `src/eventrental/controller/event_rental_controller.py` | `tests/contract/test_event_rental_controller.py` |
| `EventRentalWebView / EventRentalWebResponse`: результат → HTTP-код і JSON | `src/eventrental/view/event_rental_web_view.py,` view/event_rental_web_response.py (`dataclass` замість `record`) | `tests/unit/test_event_rental_web_view.py` |
| `EventRentalWebServer / JavalinEventRentalWebServer`: запуск на порту, маршрути, статичні файли, Jackson | `src/eventrental/web/event_rental_web_server.py` (ABC), web/fastapi_event_rental_web_server.py: FastAPI + Uvicorn замість Javalin, `json` замість Jackson, `static/` замість `resources/public` | `tests/integration/test_fastapi_web_server_integration.py` |
| `EventRentalModule (Guice)`: singleton Connection, сховище, вебсервер | `src/eventrental/di/event_rental_module.py:` композиційний корінь без бібліотеки DI | `tests/integration/test_module_factory_integration.py` |
| `GuiceRentalRequestFactory`: заявка для runtime-події через дочірній Injector | `src/eventrental/di/module_rental_request_factory.py:` `ModuleRentalRequestFactory` | `tests/integration/test_module_factory_integration.py` |
| `Main`: складання, `target/eventrental.db`, `ВІДМОВА: …`, код 1, зупинка | `src/eventrental/main.py` (функції `main`, `report_failure`, `failure_message`), `data/eventrental.db` | `tests/test_main_failure_contract.py` |
| `GET /api/EventRental` → 200 і `positions`; помилка сховища → 500 (`specs/004-event-rental-web-mvc/spec.md`) | `FastAPIEventRentalWebServer.create_app` → `EventRentalController` → `RentalRequest` → `EventRentalWebView` | `tests/integration/test_fastapi_web_server_integration.py`: успіх `::test_get_success`; відмова: `::test_get_storage_failure_500` |
| `POST /api/EventRental` → 201; R1-R4 і неправильний JSON → 400; не `NEW` → 409 (`specs/004-event-rental-web-mvc/spec.md`) | `FastAPIEventRentalWebServer.create_app` → `EventRentalController` → `RentalRequest` → `EventRentalWebView` | `tests/integration/test_fastapi_web_server_integration.py`: успіх `::test_post_success_201`; відмова: `::test_post_rejections_400_keep_data`, `::test_post_forbidden_state_409` |
| `PUT /api/EventRental/{equipmentCode}` → 200; R5 → 400; R7 → 404; R6 → 409 (`specs/004-event-rental-web-mvc/spec.md`) | `FastAPIEventRentalWebServer.create_app` → `EventRentalController` → `RentalRequest` → `EventRentalWebView` | `tests/integration/test_fastapi_web_server_integration.py`: успіх `::test_put_success_200_without_body_code`; відмова: `::test_put_rejections` |
| `DELETE /api/EventRental/{equipmentCode}` → 200; R7 → 404; R6 → 409 (`specs/004-event-rental-web-mvc/spec.md`) | `FastAPIEventRentalWebServer.create_app` → `EventRentalController` → `RentalRequest` → `EventRentalWebView` | `tests/integration/test_fastapi_web_server_integration.py`: успіх `::test_delete_success_200`; відмова: `::test_delete_rejections` |
| Статична сторінка `/` (index.html, script.js, style.css) без змін (`specs/004-event-rental-web-mvc/spec.md`) | `FastAPIEventRentalWebServer.create_app` → `EventRentalController` → `RentalRequest` → `EventRentalWebView` | `tests/integration/test_fastapi_web_server_integration.py`: успіх `::test_static_page_is_served` |
| R1: обов'язкові `equipmentCode`, `equipmentName` (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r1_equipment_code_required`, `tests/unit/test_validation_rules.py::test_r1_equipment_name_required` |
| R2: ціле число 1..100 (дробове, рядок, bool, > 100 — відмова) (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r2_quantity_integer_1_to_100` |
| R3: `AVAILABLE`, `PARTIALLY_AVAILABLE`, `UNAVAILABLE` (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r3_availability_status` |
| R4: унікальний код у заявці (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r4_unique_equipment_code` |
| R5: код у тілі PUT = код шляху (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r5_body_code_matches_path` |
| R6: зміни лише у стані `NEW`, перевіряється першим (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r6_changes_only_in_new`, `tests/unit/test_validation_rules.py::test_r6_is_checked_before_r7` |
| R7: позиція для PUT/DELETE існує (`specs/004-event-rental-web-mvc/spec.md`) | `RentalRequest.add_request_position` / `update_request_position` / `remove_request_position` | модель відмовляє й нічого не змінює: `tests/unit/test_validation_rules.py::test_r7_position_must_exist` |
| Консольні сценарії | Немає: задача 004 видалила консольні сценарії (`specs/004-event-rental-web-mvc/spec.md`, FR-014) | — |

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
- **FastAPIEventRentalWebServer**: FastAPI-реалізація вебсервера: оголошує маршрути й віддає статичні ресурси без предметної логіки.
- Інші класи предметної області, сервіси, стани, ролі й репозиторії переносяться з тими самими назвами (див. таблицю відповідності й `docs/class.mmd`).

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
