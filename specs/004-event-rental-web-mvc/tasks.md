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

- [ ] T001 Зафіксувати залежності Javalin 6.7.0, jackson-databind 2.23.1 і slf4j-simple 2.0.20 у pom.xml.
- [ ] T002 Створити структуру пакетів контролера, вигляду, вебадаптера й статичних ресурсів у src/main/java/com/eventrental та src/main/resources/public/.
- [ ] T003 Створити базові пакети тестів контролера, вигляду, інтеграції та паралелізму у src/test/java/com/eventrental/tests/.
- [ ] T004 Видалити застарілі консольні й демонстраційні точки входу: src/main/java/com/eventrental/cli/ConsoleApplication.java, src/main/java/com/eventrental/cli/ConsoleInput.java, src/main/java/com/eventrental/demo/DemoApplication.java, src/main/java/com/eventrental/demo/DemoData.java та src/main/java/com/eventrental/web/StaticHtmlGenerator.java.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільний MVC-контракт, CRUD-сховище та доменні результати, які блокують усі історії.

**⚠️ CRITICAL**: Жодна користувацька історія не починається до завершення цієї фази.

- [ ] T005 Розширити src/main/java/com/eventrental/service/PositionStorageService.java методами readPositions(), savePosition(), updatePosition(String equipmentCode, RequestPosition position) і deletePosition(String equipmentCode).
- [ ] T006 Замінити prepareCurrentDataSet у src/main/java/com/eventrental/persistence/SQLitePositionStorageService.java підготовкою таблиці лише через CREATE TABLE IF NOT EXISTS та додати CRUD для всіх рядків за equipmentCode.
- [ ] T007 Додати безвинятковий фабричний спосіб створення RequestPosition зі необроблених значень запиту в src/main/java/com/eventrental/model/RequestPosition.java, зберігши чинні перевіряючі конструктори.
- [ ] T008 Створити src/main/java/com/eventrental/model/RentalRequestResult.java з видами SUCCESS, VALIDATION_FAILURE, NOT_FOUND, STATE_CHANGE_FORBIDDEN і STORAGE_FAILURE та українським поясненням.
- [ ] T009 Додати до src/main/java/com/eventrental/model/RentalRequest.java синхронізоване читання, безпечне додавання, виправлення й видалення колекції після успішного запису в сховище.
- [ ] T010 Реалізувати перевірки R6 → R1/R2/R3/R4 або R6 → R7 або R6 → R7 → R1/R2/R3/R5 у src/main/java/com/eventrental/model/RentalRequest.java у типовому доменному результаті.
- [ ] T011 Забезпечити читання всієї таблиці та пошук/зміну/видалення за equipmentCode незалежно від rental_request_id у src/main/java/com/eventrental/persistence/SQLitePositionStorageService.java.
- [ ] T012 Додати прив'язки нових інтерфейсів та Singleton Connection, PositionStorageService і вебсервера у src/main/java/com/eventrental/di/EventRentalModule.java.

**Checkpoint**: Спільна основа готова; історії користувача можуть реалізуватися паралельно.

---

## Phase 3: User Story 1 - Перегляд і відновлення позицій заявок (Priority: P1) 🎯 MVP

**Goal**: Користувач може відкрити сторінку й побачити актуальні позиції зі SQLite або зрозумілу відмову.

**Independent Test**: Запустити застосунок, відкрити `/`, перевірити порожній або наповнений стан і помилку читання.

### Tests for User Story 1

- [ ] T013 [P] [US1] Додати перевірки контролера читання у src/test/java/com/eventrental/tests/contract/EventRentalControllerTest.java.
- [ ] T014 [P] [US1] Додати перевірки вигляду читання та помилки сховища у src/test/java/com/eventrental/tests/unit/EventRentalWebViewTest.java.
- [ ] T015 [P] [US1] Додати HTTP/JSON перевірку GET /api/EventRental у src/test/java/com/eventrental/tests/integration/JavalinEventRentalWebServerIntegrationTest.java.

### Implementation for User Story 1

- [ ] T016 [P] [US1] Створити src/main/java/com/eventrental/view/EventRentalWebResponse.java з кодом стану та даними JSON без Javalin/Jackson типів.
- [ ] T017 [P] [US1] Створити src/main/java/com/eventrental/view/EventRentalWebView.java для перетворення SUCCESS читання й STORAGE_FAILURE на HTTP 200/500 та контракти JSON.
- [ ] T018 [US1] Додати метод читання до src/main/java/com/eventrental/controller/EventRentalController.java й передати його доменний результат вигляду.
- [ ] T019 [P] [US1] Створити src/main/resources/public/index.html із таблицею позицій, порожнім станом і місцем для українських повідомлень.
- [ ] T020 [P] [US1] Створити src/main/resources/public/style.css за стилем «Мінімалістичний», тільки без CSS-/JavaScript-бібліотек.
- [ ] T021 [US1] Додати читання GET /api/EventRental і віддачу статичних ресурсів у src/main/java/com/eventrental/web/JavalinEventRentalWebServer.java.

**Checkpoint**: Користувацька історія 1 повністю працює самостійно на порту 8080.

---

## Phase 4: User Story 2 - Додавання позиції заявки (Priority: P2)

**Goal**: Користувач може додати валідну позицію через вебформу й отримати зрозумілу відмову за R1-R6.

**Independent Test**: Надіслати валідний і невалідний POST; перевірити HTTP 201/400/409/500 і оновлену таблицю.

### Tests for User Story 2

- [ ] T022 [P] [US2] Додати перевірки R1-R4, стану заявки й збереження додавання у src/test/java/com/eventrental/tests/unit/RentalRequestTest.java.
- [ ] T023 [P] [US2] Додати перевірки розбору тіла й передавання необроблених значень у src/test/java/com/eventrental/tests/contract/EventRentalControllerTest.java.
- [ ] T024 [P] [US2] Додати HTTP/JSON перевірки POST /api/EventRental у src/test/java/com/eventrental/tests/integration/JavalinEventRentalWebServerIntegrationTest.java.

### Implementation for User Story 2

- [ ] T025 [P] [US2] Додати метод POST-моделі до src/main/java/com/eventrental/model/RentalRequest.java для перевірок R6 → R1, R2, R3 → R4 та атомарного запису.
- [ ] T026 [US2] Додати у src/main/java/com/eventrental/controller/EventRentalController.java створення позиції без предметних перевірок і передачу значень моделі.
- [ ] T027 [US2] Додати у src/main/java/com/eventrental/view/EventRentalWebView.java відображення POST на HTTP 201/400/409/500 та `{"message":"..."}`.
- [ ] T028 [US2] Додати маршрут POST /api/EventRental до src/main/java/com/eventrental/web/JavalinEventRentalWebServer.java з відмовою для неправильного або не об'єктного JSON.
- [ ] T029 [P] [US2] Додати форму додавання та надсилання POST у src/main/resources/public/index.html і src/main/resources/public/script.js.

**Checkpoint**: Користувацька історія 2 повністю працює самостійно та повертає всі визначені коди.

---

## Phase 5: User Story 3 - Виправлення та видалення позиції (Priority: P3)

**Goal**: Користувач може виправити або видалити наявну позицію, кодувати код у URL і отримати HTTP 200/400/404/409/500.

**Independent Test**: Виконати PUT/DELETE для наявного, відсутнього й заблокованого станом коду; перевірити режим форми й повторне читання.

### Tests for User Story 3

- [ ] T030 [P] [US3] Додати перевірки R5, R7 і змін колекції у src/test/java/com/eventrental/tests/unit/RentalRequestTest.java.
- [ ] T031 [P] [US3] Додати перевірку передачі коду шляху й необов'язкового коду тіла у src/test/java/com/eventrental/tests/contract/EventRentalControllerTest.java.
- [ ] T032 [P] [US3] Додати HTTP/JSON перевірки PUT і DELETE у src/test/java/com/eventrental/tests/integration/JavalinEventRentalWebServerIntegrationTest.java.
- [ ] T033 [P] [US3] Додати перевірку атомарності перевірки R4 і запису у src/test/java/com/eventrental/tests/integration/RentalRequestConcurrencyTest.java.

### Implementation for User Story 3

- [ ] T034 [US3] Додати синхронізовані методи виправлення й видалення до src/main/java/com/eventrental/model/RentalRequest.java із перевірками R6 → R7 → R1/R2/R3/R5 та R6 → R7.
- [ ] T035 [US3] Додати в src/main/java/com/eventrental/controller/EventRentalController.java обробку коду шляху та необов'язкового коду тіла PUT.
- [ ] T036 [US3] Додати у src/main/java/com/eventrental/view/EventRentalWebView.java відображення PUT/DELETE на HTTP 200/400/404/409/500.
- [ ] T037 [US3] Додати маршрути PUT /api/EventRental/{equipmentCode} та DELETE /api/EventRental/{equipmentCode} у src/main/java/com/eventrental/web/JavalinEventRentalWebServer.java.
- [ ] T038 [US3] Реалізувати режим виправлення, блокування equipmentCode, кнопку скасування та DELETE у src/main/resources/public/script.js.
- [ ] T039 [US3] Кодувати equipmentCode через encodeURIComponent і показувати дані сервера як textContent у src/main/resources/public/script.js.
- [ ] T040 [US3] Очистити й повернути форму в режим додавання після успіху або лишити введені значення після відмови у src/main/resources/public/script.js.

**Checkpoint**: Повний CRUD для позицій заявок працює в вебінтерфейсі та перевіряється незалежно.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Завершити видалення старого коду, документацію, запуск і перевірки всіх історій.

- [ ] T041 Видалити пов'язані консольні й генераторні тестові класи та методи з src/test/java/com/eventrental/.
- [ ] T042 Оновити src/test/java/com/eventrental/tests/EventRentalTestRunner.java для запуску нових контролерних, виглядових, HTTP та конкурентості сценаріїв без JUnit/Surefire.
- [ ] T043 Реєструвати RentalRequest як не-Singleton й отримувати його з Guice для Main у src/main/java/com/eventrental/Main.java.
- [ ] T044 Створити контролер і вигляд, отримати вебсервер з Injector та запускати порт 8080 у src/main/java/com/eventrental/Main.java.
- [ ] T045 Додати точне повідомлення успішного запуску та українське повідомлення й код завершення 1 для зайнятого порту у src/main/java/com/eventrental/Main.java.
- [ ] T046 Додати обробник завершення для зупинки вебсервера перед закриттям singleton SQLite-з'єднання у src/main/java/com/eventrental/Main.java.
- [ ] T047 Оновити README.md командами Maven, адресою, маршрутами MVC, правилами перевірки та стилем «Мінімалістичний».
- [ ] T048 Оновити узгоджені UML-діаграми MVC у docs/class.mmd, docs/sequence.mmd і docs/component.puml.
- [ ] T049 Додати перевірку команди запуску й точного рядка консолі у src/test/java/com/eventrental/MainFailureContractTest.java.
- [ ] T050 Додати перевірку віддалення cli/demo/StaticHtmlGenerator та узгодженості README/діаграм у src/test/java/com/eventrental/tests/contract/DocumentationContractTest.java.
- [ ] T051 Запустити mvn compile exec:java за відсутніх сховищ та перевірити створення target/eventrental.db і порожню/наповнену таблицю.
- [ ] T052 Запустити mvn test-compile exec:java -Dexec.mainClass=com.eventrental.tests.EventRentalTestRunner -Dexec.classpathScope=test і усунути всі помилки.
- [ ] T053 Перезапустити mvn compile exec:java і перевірити збереження раніше записаних позицій у target/eventrental.db відповідно до quickstart.md.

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
