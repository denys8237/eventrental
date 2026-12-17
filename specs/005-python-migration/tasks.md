# Tasks: Перенесення EventRental з Java на Python

**Input**: Документи проєктування з `/specs/005-python-migration/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/api.md

**Organization**: Завдання згруповано за користувацькими історіями для незалежної реалізації та перевірки кожної історії.

## Format: `- [X] [ID] [P?] [Story?] Опис з точним шляхом`

- **[P]**: Завдання можна виконувати паралельно в різних файлах і без незавершених залежностей.
- **[Story]**: US1, US2 або US3 відповідає користувацькій історії у spec.md.
- Шляхи нижче відносні до кореня репозиторію.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Підготовка Python-проєкту та перенесення Java-поведінки в архів.

- [X] T001 Перемістити теку src/ повністю до legacy-java/src/ і перевірити контрольну суму перенесених Java-файлів.
- [X] T002 Перемістити pom.xml повністю до legacy-java/pom.xml і не змінювати архівні Java-файли.
- [X] T003 Створити кореневий проєкт Python у pyproject.toml із Python 3.14.10, uv 0.12.19, FastAPI 0.168.1, Uvicorn 0.57.0 і pytest 9.2.0.
- [X] T004 ~~Додати HTTPX 0.29.0 у dev-залежності~~ — скасовано на ітерації 2: HTTP-тести працюють із реальним сервером через `urllib`, HTTPX вилучено з `pyproject.toml`.
- [X] T005 Додати package структуру src/eventrental/__init__.py, src/eventrental/__main__.py і src/eventrental/main.py.
- [X] T006 Створити каталоги пакетів src/eventrental/model/, src/eventrental/service/, src/eventrental/controller/, src/eventrental/view/, src/eventrental/web/ і src/eventrental/static/.
- [X] T007 Додати data/ і *.db до .gitignore для постійної SQLite-БД.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Базові абстракції та сховище, які блокують усі історії користувача.

**⚠️ CRITICAL**: Жодна фаза користувацької історії не починається до завершення цієї фази.

- [X] T008 Створити enum AvailabilityStatus зі значеннями AVAILABLE, PARTIALLY_AVAILABLE і UNAVAILABLE у src/eventrental/model/availability_status.py.
- [X] T009 Створити RentalRequestResult з вкладеним enum Kind (READ_SUCCESS, POSITION_ADDED, POSITION_UPDATED, POSITION_DELETED, VALIDATION_FAILURE, NOT_FOUND, STATE_CHANGE_FORBIDDEN, STORAGE_FAILURE) як у Java в src/eventrental/model/rental_request_result.py.
- [X] T010 Створити клас RequestPosition з атрибутами equipment_code: str, equipment_name: str, requested_quantity: int і availability_status: AvailabilityStatus у src/eventrental/model/request_position.py.
- [X] T011 Реалізувати перевіряючий конструктор і безпомилковий спосіб створення RequestPosition зі сирих значень запиту у src/eventrental/model/request_position.py.
- [X] T012 Створити ABC PositionStorageService з методами prepare_current_data_set(), read_positions(), save_position(request, position), update_position(equipment_code, position) і delete_position(equipment_code) у src/eventrental/service/position_storage_service.py.
- [X] T013 Реалізувати SQLitePositionStorageService зі стандартним sqlite3 і єдиним SQL-класом у src/eventrental/persistence/sqlite_position_storage_service.py.
- [X] T014 Реалізувати CREATE TABLE IF NOT EXISTS для request_positions із колонками rental_request_id TEXT NOT NULL, equipment_code TEXT NOT NULL, equipment_name TEXT NOT NULL, requested_quantity INTEGER NOT NULL, availability_status TEXT NOT NULL і PRIMARY KEY (rental_request_id, equipment_code) у src/eventrental/persistence/sqlite_position_storage_service.py.
- [X] T015 Створити спільні pytest-фікстури тимчасових SQLite-файлів і підставних сховищ у tests/conftest.py.

**Checkpoint**: Базові абстракції й сховище готові; реалізацію користувацьких історій можна паралелізувати.

---

## Phase 3: User Story 1 - Збереження Java-поведінки в новій реалізації (Priority: P1) 🎯 MVP

**Goal**: Запустити Python-застосунок на порту 8080 із тим самим переглядом, API і статичними ресурсами Java-версії.

**Independent Test**: Запустити uv run eventrental, перевірити GET /, усі чотири маршрути та порівняти коди й українські повідомлення з Java-кодом.

### Tests for User Story 1 (required by specification)

- [X] T016 [P] [US1] Додати unit-тест класу RentalRequest для успішного читання порожньої БД і перечитування позицій у tests/unit/test_rental_request.py.
- [X] T017 [P] [US1] Додати contract-тест GET /api/EventRental із успіхом HTTP 200 і JSON {positions:[...]} у tests/integration/test_fastapi_web_server_integration.py.
- [X] T018 [P] [US1] Додати contract-тест відмови читання сховища з HTTP 500 і {"message":"Не вдалося прочитати дані."} у tests/integration/test_fastapi_web_server_integration.py.
- [X] T019 [P] [US1] Додати integration-тест тимчасового SQLite-сховища для CREATE TABLE IF NOT EXISTS, читання і збереження рядків у tests/integration/test_sqlite_position_storage_integration.py.

### Implementation for User Story 1

- [X] T020 [US1] Створити RentalRequest із UUID, Event «Корпоративна конференція» на сьогодні + 30 днів, станом NEW і колекцією RequestPosition у src/eventrental/model/rental_request.py.
- [X] T021 [P] [US1] Реалізувати читання всіх рядків request_positions у RentalRequest.read_positions() без видалення наявних рядків у src/eventrental/model/rental_request.py.
- [X] T022 [P] [US1] Створити EventRentalController для передачі розібраних значень моделі без предметних перевірок і SQL у src/eventrental/controller/event_rental_controller.py.
- [X] T023 [P] [US1] Створити EventRentalWebView для перетворення доменних результатів на HTTP-коди і JSON у src/eventrental/view/event_rental_web_view.py.
- [X] T024 [P] [US1] Створити ABC EventRentalWebServer і FastAPI-адаптер із маршрутами GET, POST, PUT і DELETE у src/eventrental/web/event_rental_web_server.py і src/eventrental/web/fastapi_event_rental_web_server.py.
- [X] T025 [US1] Перенести index.html, script.js і style.css з Java-статичних ресурсів у src/eventrental/static/ без зміни предметної UI-поведінки.
- [X] T026 [US1] Зібрати композиційний корінь у src/eventrental/main.py і __main__.py; прив'язати SQLitePositionStorageService, RentalRequest, контролер, вигляд і FastAPI-сервер до Uvicorn на порту 8080.

**Checkpoint**: User Story 1 повністю функціональна й перевіряється незалежно.

---

## Phase 4: User Story 2 - Перевірка правил R1-R7 і відсутність побічних змін (Priority: P1)

**Goal**: Забезпечити той самий порядок перевірок R1-R7 і незмінність БД та колекції після відмови.

**Independent Test**: Запустити окремі parametrized unit-тести R1-R7 із підставним сховищем і перевірити стан до й після відмови.

### Tests for User Story 2 (required by specification)

- [X] T027 [P] [US2] Додати unit-тести R1 для пустих або whitespace-only equipment_code і equipment_name з точними текстами Java у tests/unit/test_validation_rules.py.
- [X] T028 [P] [US2] Додати parametrized unit-тести R2 для дробових, числових рядків і значень поза 1-100 із текстом `Поле requestedQuantity має бути цілим числом від 1 до 100.` у tests/unit/test_validation_rules.py.
- [X] T029 [P] [US2] Додати unit-тест R3 для всіх дозволених і неприпустимих AvailabilityStatus із текстом `Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE.` у tests/unit/test_validation_rules.py.
- [X] T030 [P] [US2] Додати unit-тест R4 із повтореним equipment_code у даних сховища та текстом `Код обладнання <code> уже використано в заявці.` у tests/unit/test_validation_rules.py.
- [X] T031 [P] [US2] Додати unit-тест R5 для різних equipmentCode у тілі й шляху PUT із текстом `Код обладнання <code> у тілі має відповідати коду <pathCode> у шляху.` у tests/unit/test_validation_rules.py.
- [X] T032 [P] [US2] Додати unit-тест R6 для стану заявки, відмінного від NEW, на POST, PUT і DELETE у tests/unit/test_validation_rules.py.
- [X] T033 [P] [US2] Додати unit-тести R7 для відсутніх позицій у PUT і DELETE з текстом `Позицію з кодом обладнання <equipmentCode> не знайдено.` у tests/unit/test_validation_rules.py.
- [X] T034 [P] [US2] Додати unit-тест відмови сховища для читання, додавання, виправлення і видалення без зміни колекції у tests/unit/test_rental_request.py.

### Implementation for User Story 2

- [X] T035 [US2] Реалізувати R1 у RentalRequest.add_request_position/update_request_position: «Поле equipmentCode/equipmentName є обов'язковим і має містити текст» з відповідним українським текстом у src/eventrental/model/rental_request.py.
- [X] T036 [US2] Реалізувати R2 і R3 для requested_quantity 1-100 і AvailabilityStatus AVAILABLE/PARTIALLY_AVAILABLE/UNAVAILABLE у src/eventrental/model/rental_request.py.
- [X] T037 [US2] Реалізувати R4 для унікального equipment_code за даними сховища та R5 для необов'язкового matching equipmentCode у PUT у src/eventrental/model/rental_request.py.
- [X] T038 [US2] Реалізувати R6 перед змінами, R7 для пошуку у всій таблиці та збереження колекції тільки після успішної SQL-операції у src/eventrental/model/rental_request.py.

**Checkpoint**: Усі відмови R1-R7 незмінюють БД і колекцію й повертають типізований доменний результат.

---

## Phase 5: User Story 3 - Contract-тестування маршрутів і заміна Java-інфраструктури (Priority: P2)

**Goal**: Дати єдину команду pytest для перевірки успіхів, відмов, контрактів і ізольованих SQLite-сценаріїв.

**Independent Test**: Видалити data/*.db або працювати у чистому каталозі, потім виконати uv run pytest і отримати успішний результат.

### Tests for User Story 3 (required by specification)

- [X] T039 [P] [US3] Додати contract-тест успішного POST /api/EventRental з HTTP 201 і {"message":"Позицію додано."} у tests/integration/test_fastapi_web_server_integration.py.
- [X] T040 [P] [US3] Додати contract-тест відмов POST /api/EventRental для неправильного JSON, R1-R4, R6 і storage failure у tests/integration/test_fastapi_web_server_integration.py.
- [X] T041 [P] [US3] Додати contract-тест успішного PUT /api/EventRental/{equipmentCode} з HTTP 200 і {"message":"Позицію виправлено."} у tests/integration/test_fastapi_web_server_integration.py.
- [X] T042 [P] [US3] Додати contract-тест відмов PUT для неправильного JSON, R1-R3/R5, HTTP 404/R7, R6 і storage failure у tests/integration/test_fastapi_web_server_integration.py.
- [X] T043 [P] [US3] Додати contract-тест успішного DELETE /api/EventRental/{equipmentCode} з HTTP 200 і {"message":"Позицію видалено."} у tests/integration/test_fastapi_web_server_integration.py.
- [X] T044 [P] [US3] Додати contract-тест відмов DELETE для HTTP 404/R7, R6 і storage failure у tests/integration/test_fastapi_web_server_integration.py.
- [X] T045 [P] [US3] Додати unit-тест controller/view-контрактів із підставним сховищем без фактичного SQLite у tests/contract/test_event_rental_controller.py і tests/unit/test_event_rental_web_view.py.
- [X] T046 [US3] Додати integration-тест повного POST→GET→PUT→DELETE циклу через реальний сервер і urllib із тимчасовою БД у tests/integration/test_fastapi_web_server_integration.py.

### Implementation for User Story 3

- [X] T047 [US3] Реалізувати у FastAPI-адаптері розпізнавання неправильного або не об'єктного JSON з HTTP 400 і {"message":"Некоректне JSON-тіло запиту."} у src/eventrental/web/fastapi_event_rental_web_server.py.
- [X] T048 [US3] Реалізувати у FastAPI-адаптері POST, PUT і DELETE маршрути без предметних перевірок і SQL у src/eventrental/web/fastapi_event_rental_web_server.py.
- [X] T049 [US3] Реалізувати запуск Uvicorn на порту 8080; успішне повідомлення `Вебсервер запущено: http://localhost:8080/`; при зайнятому порту вивести `ВІДМОВА: Порт 8080 зайнятий.` і завершити процес кодом 1 у src/eventrental/main.py.
- [X] T050 [US3] Додати статичне обслуговування / через StaticFiles(directory=..., html=True) у src/eventrental/web/fastapi_event_rental_web_server.py.

**Checkpoint**: Усі чотири маршрути перевірені окремо для успіху й відмови, а тестовий набір не потребує постійної БД.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Документація, актуалізація UML/CRC, послідовність запуску і фінальна перевірка міграції.

- [X] T051 [P] Оновити README.md командами uv sync, uv run eventrental, uv run pytest, адресою, маршрутами, правилами R1-R7, розділом про стиль сторінки й MVC-архітектурою.
- [X] T052 [P] Оновити docs/class.mmd, docs/sequence.mmd, docs/state.mmd і docs/component.puml відповідно до Python-структури.
- [X] T053 Створити docs/crc.md у форматі таблиці «Клас — Обов'язки — Співвиконавці».
- [X] T054 Актуалізувати docs/class-diagram.md, docs/sequence-diagram.md, docs/state-diagram.md, docs/use-case-diagram.md і docs/crc-cards.md за Python-кодом.
- [X] T055 Перевірити, що docs/crc.xlsx і docs/usecase.puml не змінені порівняно з контрольним станом git.
- [X] T056 [P] Перевірити сценарії quickstart.md у specs/005-python-migration/quickstart.md після запуску uv run eventrental.
- [X] T057 Перевірити архів legacy-java контрольними сумами з попереднього стану і відсутність змін до Java-коду.
- [X] T058 Запустити uv run pytest і усунути всі падіння unit-, integration- і contract-тестів.
- [X] T059 Перевірити, що робота виконана в поточній гілці `individual` і що нова специфікація посилається на останню виконану задачу `004`.
- [X] T060 Перевірити порядок джерел поведінки: Java-код у `legacy-java/src`, поточна специфікація задачі та папка `docs/`; неоднозначності уточнювати окремо.
- [X] T061 Порівняти предметні класи, таблиці, маршрути, поля даних і правила перевірки з Java-версією та відхилити нові елементи, які не описані джерелами переносної поведінки.
- [X] T062 [P] Додати тест зайнятого порту: очікувати вивід `ВІДМОВА: Порт 8080 зайнятий.` і код завершення процесу `1`.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Немає залежностей; можна почати одразу.
- **Foundational (Phase 2)**: Залежить від завершення Setup і блокує всі користувацькі історії.
- **User Stories (Phase 3+)**: Усі залежать від завершення Foundational.
- **Polish (Phase N)**: Залежить від завершення бажаних користувацьких історій.

### User Story Dependencies

- **US1 (P1)**: Може початися після Foundational; не залежить від US2 і US3.
- **US2 (P1)**: Може початися після Foundational; перевіряє модель і сховище US1 без HTTP-залежності.
- **US3 (P2)**: Може початися після Foundational; інтегрує контролер, вигляд і FastAPI з моделлю US1/US2.

### Within Each User Story

- Тести пишуться першими й мають падати до реалізації.
- Моделі й абстракції перед їхніми сервісами.
- Контролер і вигляд перед FastAPI-інтеграцією.
- Успішна реалізація історії перед переходом до наступної перевірки.

---

## Parallel Opportunities

- У Phase 1 завдання T003-T007 можна виконувати паралельно після переміщення Java-файлів.
- У Phase 2 моделі T008-T011 і інтерфейс T012 можна розробляти паралельно; SQLite T013-T014 після схеми T012.
- У Phase 3 тестові завдання T016-T019 і паралельні модулі T022-T025 можна виконувати окремими командами.
- У Phase 4 усі tests R1-R7 T027-T034 можна виконувати паралельно; реалізацію правил T035-T38 розподілити за функціями RentalRequest.
- У Phase 5 усі contract-тести T039-T45 можна виконувати паралельно після стабільного API; integration-тест T46 залежить від маршрутизатора.
- Різні користувацькі історії можуть працювати паралельно різні учасники після завершення Foundational.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1: Setup.
2. Завершити Phase 2: Foundational.
3. Завершити Phase 3: User Story 1.
4. Зупинитися й перевірити незалежно запуск `/` і GET /api/EventRental.
5. Розгорнути або продемонструвати MVP лише після проходження перевірок US1.

### Incremental Delivery

1. Завершити Setup і Foundational → готова основа.
2. Додати US1 → перевірити перегляд і сховище → продемонструвати MVP.
3. Додати US2 → перевірити R1-R7 → продемонструвати відмовостійкість.
4. Додати US3 → перевірити всі маршрути й повний цикл → випустити повну версію.
5. Завершити Polish → узгодити документацію й остаточний набір тестів.

## Notes

- [P] означає різні файли або незалежні перевірки без незавершених залежностей.
- [Story] у фазах користувацьких історій забезпечує трасованість до spec.md.
- Кожне завдання має точний шлях і може бути виконане окремо.
- Для змінних даних тестування використовує тимчасову БД або підставне сховище.

## Phase 6: Convergence

- [X] T063 Актуалізувати UML-діаграми й CRC-документацію у docs/class.mmd, docs/sequence.mmd, docs/state.mmd, docs/component.puml, docs/class-diagram.md, docs/sequence-diagram.md, docs/state-diagram.md, docs/crc-cards.md і docs/crc.md за Python-кодом зі збереженням нотації per FR-020/SC-007.
- [X] T064 Перенести Java unit-, integration- і contract-перевірки у pytest для моделей, R4-R7, storage failures, controller/view, маршрутів і повного ASGI-циклу; використовувати tests/support/FakePositionStorageService та ізольовану SQLite per FR-014/FR-016/FR-017/FR-018/SC-002-005.
- [X] T065 Розрізнити зайнятий порт 8080 і неочікувану помилку запуску у src/eventrental/main.py, зберігши точні українські повідомлення (`ВІДМОВА: Порт 8080 зайнятий.` / `ВІДМОВА: Не вдалося запустити вебсервер.`) і код завершення 1 для будь-якої відмови запуску, як `System.exit(1)` у Java per FR-013/US3/AC1.
- [X] T066 Перенести класи предметної області, репозиторії, ролі, сервіси, стани й EventRentalWebResponse із legacy-java до Python з тими самими назвами класів і поведінкою; перенести Java-тести до pytest, додати таблицю відповідності кожного класу в specs/005-python-migration/spec.md та актуалізувати docs Python-коду, замінивши Guice на композиційний корінь. legacy-java, docs/crc.xlsx і docs/usecase.puml не змінювати.
