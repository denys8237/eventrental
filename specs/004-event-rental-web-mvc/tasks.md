# Tasks: Вебінтерфейс MVC для позицій заявок EventRental

**Input**: Design documents from `/specs/004-event-rental-web-mvc/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Тестові завдання включені, бо план і сценарії перевірки вимагають контролер, вигляд, HTTP-маршрути та атомарність R4.

**Organization**: Завдання розбиті за користувацькими історіями для незалежної реалізації та перевірки.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Завдання можна виконувати паралельно (різні файли, без залежності від незавершених завдань).
- **[Story]**: Користувацька історія (US1, US2, US3).
- Усі описання містять точний шлях до файлу.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Додати вебзалежності та базову структуру проєкту.

- [X] T001 Зафіксувати залежності Javalin 6.7.0, jackson-databind 2.23.1 і slf4j-simple 2.0.20 у pom.xml.
- [X] T002 Створити структуру пакетів контролера, вигляду, вебадаптера й статичних ресурсів у src/main/java/com/eventrental та src/main/resources/public/.
- [X] T003 Створити базові пакети тестів контролера, вигляду, інтеграції та паралелізму у src/test/java/com/eventrental/tests/.
- [X] T004 Видалити застарілі консольні й демонстраційні точки входу: src/main/java/com/eventrental/cli/ConsoleApplication.java, src/main/java/com/eventrental/cli/ConsoleInput.java, src/main/java/com/eventrental/demo/DemoApplication.java, src/main/java/com/eventrental/demo/DemoData.java та src/main/java/com/eventrental/web/StaticHtmlGenerator.java.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільний MVC-контракт, CRUD-сховище та доменні результати, які блокують усі історії.

**⚠️ CRITICAL**: Жодна користувацька історія не починається до завершення цієї фази.

- [X] T005 Розширити src/main/java/com/eventrental/service/PositionStorageService.java методами readPositions(), savePosition(), updatePosition(String equipmentCode, RequestPosition position) і deletePosition(String equipmentCode).
- [X] T006 Замінити prepareCurrentDataSet у src/main/java/com/eventrental/persistence/SQLitePositionStorageService.java підготовкою таблиці лише через CREATE TABLE IF NOT EXISTS та додати CRUD для всіх рядків за equipmentCode.
- [X] T007 Додати безвинятковий фабричний спосіб створення RequestPosition зі необроблених значень запиту в src/main/java/com/eventrental/model/RequestPosition.java, зберігши чинні перевіряючі конструктори.
- [X] T008 Створити src/main/java/com/eventrental/model/RentalRequestResult.java з типізованими різними успіхами додавання, виправлення й видалення, відмовами та конкретними українськими поясненнями.
- [X] T009 Додати до src/main/java/com/eventrental/model/RentalRequest.java синхронізоване читання, безпечне додавання, виправлення й видалення колекції після успішного запису в сховище.
- [X] T010 Реалізувати в src/main/java/com/eventrental/model/RentalRequest.java перевірки R6 → R1/R2/R3/R4 для POST, R6 → R7 для DELETE і R6 → R7 → R1/R2/R3/R5 для PUT, без мутації після відмови.
- [X] T011 Забезпечити читання всієї таблиці та пошук/зміну/видалення за equipmentCode незалежно від rental_request_id і PositionStorageException у всіх методах SQLitePositionStorageService.
- [X] T012 Додати прив'язки Singleton Connection, PositionStorageService і вебсервера у src/main/java/com/eventrental/di/EventRentalModule.java.

**Checkpoint**: Спільна основа готова; історії користувача можуть реалізуватися паралельно.

---

## Phase 3: User Story 1 - Перегляд і відновлення позицій заявок (Priority: P1) 🎯 MVP

**Goal**: Користувач може відкрити сторінку й побачити актуальні позиції зі SQLite або зрозумілу відмову.

**Independent Test**: Запустити застосунок, відкрити `/`, перевірити порожній або наповнений стан і помилку читання.

### Tests for User Story 1

- [X] T013 [P] [US1] Додати перевірки контролера читання у src/test/java/com/eventrental/tests/contract/EventRentalControllerTest.java.
- [X] T014 [P] [US1] Додати перевірки вигляду читання та помилки сховища у src/test/java/com/eventrental/tests/unit/EventRentalWebViewTest.java.
- [X] T015 [P] [US1] Додати HTTP/JSON перевірку GET /api/EventRental у src/test/java/com/eventrental/tests/integration/JavalinEventRentalWebServerIntegrationTest.java.

### Implementation for User Story 1

- [X] T016 [P] [US1] Створити src/main/java/com/eventrental/view/EventRentalWebResponse.java з кодом стану та даними JSON без Javalin/Jackson типів.
- [X] T017 [P] [US1] Створити src/main/java/com/eventrental/view/EventRentalWebView.java для перетворення типізованих результатів на HTTP-відповіді без порівняння текстів повідомлень.
- [X] T018 [US1] Реалізувати MVC-контракт у src/main/java/com/eventrental/controller/EventRentalController.java: лише RentalRequest і EventRentalWebView; читання позицій через модель.
- [X] T019 [P] [US1] Створити src/main/resources/public/index.html із таблицею позицій, точним порожнім станом і місцем для українських повідомлень.
- [X] T020 [P] [US1] Створити src/main/resources/public/style.css за стилем «Мінімалістичний», тільки без CSS-/JavaScript-бібліотек.
- [X] T021 [US1] Реалізувати GET та статичні ресурси через контракт запуску/зупинки у src/main/java/com/eventrental/web/JavalinEventRentalWebServer.java.

**Checkpoint**: Користувацька історія 1 повністю працює самостійно на порту 8080.

---

## Phase 4: User Story 2 - Додавання позиції заявки (Priority: P2)

**Goal**: Користувач може додати валідну позицію через вебформу й отримати зрозумілу відмову за R1-R6.

**Independent Test**: Надіслати валідний і невалідний POST; перевірити HTTP 201/400/409/500 і оновлену таблицю.

### Tests for User Story 2

- [X] T022 [P] [US2] Додати перевірки порядку R1-R4, стану заявки, збереження додавання й незмінності даних після відмови у src/test/java/com/eventrental/tests/unit/RentalRequestTest.java.
- [X] T023 [P] [US2] Додати перевірки передачі необроблених значень у src/test/java/com/eventrental/tests/contract/EventRentalControllerTest.java.
- [X] T024 [P] [US2] Додати HTTP/JSON перевірки POST і неправильного JSON у src/test/java/com/eventrental/tests/integration/JavalinEventRentalWebServerIntegrationTest.java.

### Implementation for User Story 2

- [X] T025 [P] [US2] Додати метод POST-моделі до src/main/java/com/eventrental/model/RentalRequest.java для перевірок R6 → R1 → R2 → R3 → R4 та атомарного запису.
- [X] T026 [US2] Додати у src/main/java/com/eventrental/controller/EventRentalController.java створення RequestPosition без предметних перевірок і передачу моделі.
- [X] T027 [US2] Додати у src/main/java/com/eventrental/view/EventRentalWebView.java відображення POST на HTTP 201/400/409/500 без порівняння текстів.
- [X] T028 [US2] Додати маршрут POST до src/main/java/com/eventrental/web/JavalinEventRentalWebServer.java зі спільним розбором запиту та 400 для неправильного/необ'єктного JSON.
- [X] T029 [P] [US2] Додати форму додавання та надсилання POST у src/main/resources/public/index.html і src/main/resources/public/script.js без клієнтської валідації.

**Checkpoint**: Користувацька історія 2 повністю працює самостійно та повертає всі визначені коди.

---

## Phase 5: User Story 3 - Виправлення та видалення позиції (Priority: P3)

**Goal**: Користувач може виправити або видалити наявну позицію, кодувати код у URL і отримати HTTP 200/400/404/409/500.

**Independent Test**: Виконати PUT/DELETE для наявного, відсутнього й заблокованого станом коду; перевірити режим форми й повторне читання.

### Tests for User Story 3

- [X] T030 [P] [US3] Додати перевірки порядку R5, R7, незмінності колекції після відмови й змін колекції у src/test/java/com/eventrental/tests/unit/RentalRequestTest.java.
- [X] T031 [P] [US3] Додати перевірку передачі RequestPosition, коду шляху й необов'язкового коду тіла у src/test/java/com/eventrental/tests/contract/EventRentalControllerTest.java.
- [X] T032 [P] [US3] Додати HTTP/JSON перевірки PUT/DELETE, статусів, malformed JSON і закодованих URL у src/test/java/com/eventrental/tests/integration/JavalinEventRentalWebServerIntegrationTest.java.
- [X] T033 [P] [US3] Додати перевірку атомарності перевірки R4 і запису у src/test/java/com/eventrental/tests/integration/RentalRequestConcurrencyTest.java.

### Implementation for User Story 3

- [X] T034 [US3] Додати синхронізовані методи виправлення й видалення з RequestPosition до src/main/java/com/eventrental/model/RentalRequest.java із перевірками R6 → R7 → R1 → R2 → R3 → R5 та R6 → R7.
- [X] T035 [US3] Додати в src/main/java/com/eventrental/controller/EventRentalController.java створення RequestPosition й передачу коду шляху та позиції моделі.
- [X] T036 [US3] Додати у src/main/java/com/eventrental/view/EventRentalWebView.java відображення типізованих результатів PUT/DELETE на HTTP 200/400/404/409/500.
- [X] T037 [US3] Додати маршрути PUT/DELETE і спільне розбирання JSON до src/main/java/com/eventrental/web/JavalinEventRentalWebServer.java.
- [X] T038 [US3] Реалізувати режим виправлення, кнопку скасування та DELETE у src/main/resources/public/script.js.
- [X] T039 [US3] Кодувати equipmentCode через encodeURIComponent і показувати дані сервера як textContent у src/main/resources/public/script.js.
- [X] T040 [US3] Реалізувати повідомлення про успіх/відмову й очищення/режим форми у src/main/resources/public/script.js без перевірки введених даних.

**Checkpoint**: Повний CRUD для позицій заявок працює в вебінтерфейсі та перевіряється незалежно.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Завершити видалення старого коду, документацію, запуск і перевірки всіх історій.

- [X] T041 Видалити пов'язані консольні й генераторні тестові класи та методи з src/test/java/com/eventrental/.
- [X] T042 Оновити src/test/java/com/eventrental/tests/EventRentalTestRunner.java для нових MVC/HTTP сценаріїв і повернути предметні та інтеграційні тести.
- [X] T043 Отримувати RentalRequest через GuiceRentalRequestFactory з Injector; лишити в модулі лише зв'язки Connection, PositionStorageService і вебсервера.
- [X] T044 Створити Event, RentalRequest, вигляд і контролер та запускати інжектований сервер на порті 8080 у src/main/java/com/eventrental/Main.java.
- [X] T045 Розпізнавати зайнятий порт за типом винятку, показувати українську помилку SQLite й завершувати з кодом 1 у src/main/java/com/eventrental/Main.java.
- [X] T046 Додати обробник завершення, що зупиняє вебсервер і закриває SQLite навіть під час старту; прибрати невживаний closeConnection.
- [X] T047 Оновити README.md описом MVC/інфраструктури, HTTP-кодами порушень правил, командами Maven і зупинкою Ctrl+C.
- [X] T048 Оновити узгоджені UML/Mermaid/PlantUML-діаграми та CRC-картки відповідно до MVC у docs/.
- [X] T049 Додати перевірку помилок запуску у src/test/java/com/eventrental/MainFailureContractTest.java.
- [X] T050 Зберегти змістовні контракти типів/методів, дзеркал, CRC і групування у src/test/java/com/eventrental/tests/contract/DocumentationContractTest.java.
- [X] T051 Перевірити початковий стан і синхронізацію колекції з БД без використання постійної тестової бази.
- [X] T052 Запустити mvn test-compile exec:java -Dexec.mainClass=com.eventrental.tests.EventRentalTestRunner -Dexec.classpathScope=test і усунути всі помилки.
- [X] T053 Перевірити повний шлях вебсторінка → модель → база даних і завершення процесів без зайнятого порту 8080.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Немає залежностей; можна починати одразу.
- **Foundational (Phase 2)**: Залежить від завершення Setup і БЛОКУЄ всі історії користувача.
- **User Stories (Phase 3+)**: Усі залежать від завершення Foundational.
  - Можна виконувати паралельно різними розробниками.
  - Або послідовно за P1 → P2 → P3.
- **Polish (Final Phase)**: Залежить від усіх потрібних історій.

### User Story Dependencies

- **US1 (P1)**: Починається після Foundational і не залежить від US2/US3.
- **US2 (P2)**: Починається після Foundational і перевіряє спільну модель незалежно від US3.
- **US3 (P3)**: Починається після Foundational і повторно використовує спільні MVC-компоненти US1/US2 без порушення незалежності.

### Within Each User Story

- Тестові завдання слід завершити й перевірити падіння до реалізації.
- Моделі перед контролерами та виглядами.
- Контролер перед HTTP-реєстрацією маршруту.
- Кожна історія завершується перевіркою її незалежного сценарію.

---

## Parallel Execution Examples

### Parallel Example: User Story 1

```text
T013 EventRentalControllerTest
T014 EventRentalWebViewTest
T015 JavalinEventRentalWebServerIntegrationTest
T016 EventRentalWebResponse
T017 EventRentalWebView
T019 index.html
T020 style.css
T021 Javalin GET route
```

### Parallel Example: User Story 2

```text
T022 RentalRequestTest
T023 EventRentalControllerTest
T024 Javalin POST integration
T026 EventRentalController POST
T029 index.html and script.js
```

### Parallel Example: User Story 3

```text
T030 RentalRequestTest
T031 EventRentalControllerTest
T032 Javalin PUT/DELETE integration
T033 RentalRequestConcurrencyTest
T038-040 Frontend edit/delete behavior
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1: Setup.
2. Завершити Phase 2: Foundational.
3. Завершити Phase 3: User Story 1.
4. Перевірити порожній і наповнений стан GET через браузер.
5. Зупинитися до наступних операцій зміни.

### Incremental Delivery

1. Завершити Setup і Foundational.
2. Додати US1 → перевірити читання → продемонструвати MVP.
3. Додати US2 → перевірити POST/відмови.
4. Додати US3 → перевірити PUT/DELETE й режим виправлення.
5. Завершити Polish і повний регресійний runner.

### Parallel Team Strategy

1. Команда разом завершує Setup і Foundational.
2. Після Foundational:
   - Розробник A: US1.
   - Розробник B: US2.
   - Розробник C: US3.
3. Останній цикл інтегрує Main, ресурси, документацію й регресію.

---

## Notes

- [P] позначає завдання в різних файлах без залежності від незавершених завдань.
- [Story] позначає належність до конкретної користувацької історії.
- Кожна користувацька історія є незалежно реалізованою та перевірюваною.
- Зберігати перевірки в поточному runner без JUnit/Surefire.
- Комітити після кожного завдання або логічної групи.
- Не змінювати предметні класи поза потребами цих історій.
