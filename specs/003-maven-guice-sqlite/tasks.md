# Tasks: SQLite та Google Guice для EventRental

**Input**: Design documents from `/specs/003-maven-guice-sqlite/`

**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/, quickstart.md

**Tests**: Тестові завдання включені, оскільки план передбачає unit-, integration- і contract-перевірки.

**Organization**: Завдання згруповано за сценаріями користувача, щоб кожну історію можна було реалізувати й перевірити окремо.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Завдання паралельне — використовує інші файли або не залежить від незавершених завдань.
- **[Story]**: Мітка сценарію користувача у форматі US1, US2 або US3.
- Кожне завдання містить точний шлях до файлу.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Перетворити поточну Java-збірку на одномодульний Maven-проєкт без зміни предметних сценаріїв.

- [X] T001 Створити Maven-конфігурацію `pom.xml` з артефактом `eventrental`, компілятором Java 21 (`release=21`), Guice 7.0.0, sqlite-jdbc 3.55.0.0 та Maven Exec плагіном.
- [X] T002 Перенести production-класи з `src/com/eventrental/` до стандартного Maven-каталогу `src/main/java/com/eventrental/`, зберігши пакети й наявні класи.
- [X] T003 Перенести тести з `tests/` до стандартного Maven-каталогу `src/test/java/com/eventrental/tests/`, зберігши підкаталоги `unit/`, `integration/` і `contract/`.
- [X] T004 Налаштувати в `pom.xml` test- та exec-класифікатори для запуску `com.eventrental.Main` і `com.eventrental.tests.EventRentalTestRunner` через Maven.
- [X] T005 Перевірити точку входу в `src/main/java/com/eventrental/Main.java`, зберігши консольний запуск без аргументів після перенесення каталогу вихідного коду.

**Checkpoint**: Maven-проєкт компілюється зі стандартних каталогів, а команди Exec мають головний застосунок і test runner.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільну абстракцію сховища, SQLite-інфраструктуру та контракти даних для всіх сценаріїв.

**⚠️ CRITICAL**: Жодна фаза сценарію не може початися до завершення цих завдань.

- [X] T006 Створити доменно орієнтований інтерфейс сховища позицій у `src/main/java/com/eventrental/service/PositionStorageService.java` з операціями збереження, читання й підготовки поточного набору; абстракція не залежить від пакета `persistence`.
- [X] T007 Створити `src/main/java/com/eventrental/persistence/SQLitePositionStorageService.java` з локальним JDBC-шляхом `jdbc:sqlite:target/eventrental.db`, параметризованими SQL-запитами та усіма DDL/INSERT/DELETE/SELECT операціями.
- [X] T008 Створити в `src/main/java/com/eventrental/di/EventRentalModule.java` модуль `AbstractModule`, який прив'язує лише `PositionStorageService` до singleton `SQLitePositionStorageService` і надає спільний singleton `Connection` методом `@Provides`.
- [X] T009 Створити запис моделі рядка збережених позицій у `src/main/java/com/eventrental/service/RequestPositionRow.java` для п'яти стовпців `rental_request_id`, `equipment_code`, `equipment_name`, `requested_quantity` і `availability_status`.
- [X] T010 Створити інтерфейс фабрики заявок `src/main/java/com/eventrental/service/RentalRequestFactory.java` з методом `create(Event)` і реалізацію `src/main/java/com/eventrental/di/GuiceRentalRequestFactory.java` через `createChildInjector` і `getInstance(RentalRequest.class)`.
- [X] T011 Оновити конструкцію заявок у `src/main/java/com/eventrental/model/RentalRequest.java`, додавши конструктор `@Inject RentalRequest(Event, PositionStorageService)` і запис позиції лише після успішного збереження.
- [X] T012 Оновити створення заявки в `src/main/java/com/eventrental/service/RentalRequestService.java`, щоб залежати від `RentalRequestFactory` і викликати `create(Event)` замість `new RentalRequest(...)` у production-коді.
- [X] T013 Оновити `src/main/java/com/eventrental/Main.java`, створивши кореневий `Injector` із `com.eventrental.di.EventRentalModule`, реалізацію фабрики звичайним `new` і передавши її сервісу; отримати спільний `Connection` та закрити його після завершення застосунку, включно з помилками.
- [X] T014 Додати перевірку інверсії залежностей у `src/test/java/com/eventrental/tests/contract/DocumentationContractTest.java`, щоб доменні класи не імпортували Guice `Injector` або AssistedInject.

**Checkpoint**: Є готова абстракція сховища, Guice-composition root і фабрика створення заявок із runtime-`Event`.

---

## Phase 3: User Story 1 - Збереження позицій заявки в базі даних (Priority: P1) 🎯 MVP

**Goal**: Автоматично зберігати валідну позицію `LIGHT = 2` у SQLite, очищати всю таблицю перед запуском сценарію й не змінювати пам'ять заявки при помилці запису.

**Independent Test**: Запустити demo; прочитати `target/eventrental.db` і підтвердити запис із `LIGHT`, назвою обладнання, кількістю `2`, статусом `UNAVAILABLE`, а повторний запуск без `mvn clean` не має накопичувати дублікати.

### Tests for User Story 1

- [X] T015 [P] [US1] Перевести всі наявні тести, що викликають `new RentalRequest(event)`, на `new RentalRequest(event, fakePositionStorageService)` із тестовою підміною `PositionStorageService`; у `src/test/java/com/eventrental/tests/unit/RentalRequestTest.java` перевірити, що після помилки запису позиція відсутня в пам'яті.
- [X] T016 [P] [US1] Додати unit-тест п'яти атрибутів у `src/test/java/com/eventrental/tests/unit/RequestPositionTest.java`: `rental_request_id` береться з UUID заявки, код і назва — з `Equipment`, кількість — з `RequestItem`, початковий `availability_status = UNAVAILABLE`.
- [X] T017 [P] [US1] Додати SQLite integration-перевірку в `src/test/java/com/eventrental/tests/integration/SQLitePositionStorageIntegrationTest.java` для створення таблиці з рівно п'ятьма стовпцями: `rental_request_id TEXT NOT NULL`, `equipment_code TEXT NOT NULL`, `equipment_name TEXT NOT NULL`, `requested_quantity INTEGER NOT NULL більше нуля`, `availability_status TEXT NOT NULL одне з AVAILABLE, PARTIALLY_AVAILABLE, UNAVAILABLE`.
- [X] T018 [P] [US1] Додати перевірку запуску й повторного запуску в `src/test/java/com/eventrental/tests/integration/SQLitePositionStorageIntegrationTest.java`: повна очистка таблиці `request_positions` на початку кожного запуску, запис лише поточного набору та складений первинний ключ (`rental_request_id`, `equipment_code`).
- [X] T019 [P] [US1] Додати contract-перевірку відмови запису в `src/test/java/com/eventrental/tests/contract/DemoConsoleContractTest.java`: очікувати `ВІДМОВА: Не вдалося зберегти позицію заявки: <коротка причина>`, без рядків успіху БД/HTML і невдалий код процесу.

### Implementation for User Story 1

- [X] T020 [US1] Реалізувати у `src/main/java/com/eventrental/persistence/SQLitePositionStorageService.java` створення таблиці `request_positions`, очищення всієї таблиці на початку кожного запуску та параметризовані INSERT/SELECT.
- [X] T021 [US1] Обмежити у `src/main/java/com/eventrental/model/RentalRequest.java` метод `addPosition(RequestPosition)` станом `NEW`; спочатку викликати збереження, потім додавати позицію до in-memory списку.
- [X] T022 [US1] Інтегрувати підготовку сховища на початку запуску в `src/main/java/com/eventrental/demo/DemoApplication.java` і `src/main/java/com/eventrental/cli/ConsoleApplication.java`: очистити всю таблицю `request_positions` перед сценаріями, а в demo зберегти позицію `LIGHT = 2`.
- [X] T023 [US1] Реалізувати в `src/main/java/com/eventrental/service/RentalRequestService.java` явну українську відмову при помилці сховища та припинення подальшого demo-шляху для невдалого запису.

**Checkpoint**: US1 самостійно перевіряє схему SQLite, повне очищення таблиці при кожному запуску, успішний запис і rollback позиції в пам'яті при помилці.

---

## Phase 4: User Story 2 - Отримання заявки через Google Guice (Priority: P1)

**Goal**: Зібрати production-залежності через `Main -> Injector -> фабрика -> дочірній Injector -> RentalRequest`, без AssistedInject і прямого `new RentalRequest(...)`.

**Independent Test**: Запустити demo; перевірити створення кореневого Injector, прив'язку `PositionStorageService` до SQLite, звичайний `new` фабрики в точці складання та впроваджений сервіс у заявці.

### Tests for User Story 2

- [X] T024 [P] [US2] Додати Guice unit/integration-тест в `src/test/java/com/eventrental/tests/integration/GuiceFactoryIntegrationTest.java`, який перевіряє зв'язання runtime-`Event` дочірнім Injector і отримання `RentalRequest` через `getInstance`.
- [X] T025 [P] [US2] Додати contract-тест в `src/test/java/com/eventrental/tests/contract/DocumentationContractTest.java`, що забороняє `FactoryModuleBuilder`, AssistedInject і залежність домену від `Injector`.
- [X] T026 [P] [US2] Додати перевірку прив'язок у `src/test/java/com/eventrental/tests/integration/GuiceFactoryIntegrationTest.java`: модуль у `com.eventrental.di` прив'язує лише `PositionStorageService` до singleton SQLite-реалізації та надає той самий singleton `Connection` через `@Provides`; кілька ін'єкцій отримують той самий сервіс і з'єднання.

### Implementation for User Story 2

- [X] T027 [US2] Доповнити `src/main/java/com/eventrental/di/GuiceRentalRequestFactory.java`, щоб прив'язувати runtime-`Event` методом `bind(Event.class).toInstance(event)`, створювати `createChildInjector` і повернути `injector.getInstance(RentalRequest.class)`.
- [X] T028 [US2] Оновити `src/main/java/com/eventrental/service/RentalRequestService.java`, щоб отримувати заявку через інтерфейс `RentalRequestFactory` і не створювати `RentalRequest` напряму.
- [X] T029 [US2] Оновити ланцюжок `src/main/java/com/eventrental/demo/DemoApplication.java`, `src/main/java/com/eventrental/cli/ConsoleApplication.java` і точку складання `src/main/java/com/eventrental/Main.java`, щоб усі створення `RentalRequestService` отримували `RentalRequestFactory`, створену звичайним `new` у composition root, і жоден production-шлях не створював `RentalRequest` напряму.
- [X] T030 [US2] Додати анотації Guice та перевірки в `src/main/java/com/eventrental/model/RentalRequest.java`, щоб діставати `PositionStorageService` тільки через `@Inject` конструктор і не зберігати посилання на `Injector`.

**Checkpoint**: US2 перевіряє повний ланцюжок Guice і відсутність статичного або AssistedInject механізму для заявки.

---

## Phase 5: User Story 3 - Створення статичної вебсторінки зі збережених даних (Priority: P2)

**Goal**: Після demo-прогону прочитати SQLite та створити UTF-8 таблицю у `target/eventrental.html` із екранованими п'ятьма стовпцями.

**Independent Test**: Запустити застосунок; відкрити `target/eventrental.html` без сервера і підтвердити п'ять екранованих стовпців та ті самі збережені значення; порожній SELECT має дати заголовки без рядків даних.

### Tests for User Story 3

- [X] T031 [P] [US3] Додати integration-тест у `src/test/java/com/eventrental/tests/integration/HtmlGeneratorIntegrationTest.java`, який перевіряє читання через той самий singleton `PositionStorageService`, що використовує `RentalRequest`, значення з SQLite у всіх п'яти клітинках та порожній набір із заголовками без рядків.
- [X] T032 [P] [US3] Додати перевірку UTF-8 і HTML-текстового escape у `src/test/java/com/eventrental/tests/unit/HtmlGeneratorTest.java`: `&` → `&amp;`, `<` → `&lt;`, `>` → `&gt;`, `"` → `&quot;`, `'` → `&#39;` у клітинках, включно з Unicode у назві обладнання.
- [X] T033 [P] [US3] Додати contract-перевірку у `src/test/java/com/eventrental/tests/contract/CliContractTest.java`, що після всіх наявних повідомлень останніми рядками йдуть два точні рядки успіху БД і HTML.
- [X] T034 [P] [US3] Додати тест помилок у `src/test/java/com/eventrental/tests/integration/HtmlGeneratorIntegrationTest.java`: помилка читання або генерації друкує `ВІДМОВА: ...`, пропускає невиконаний рядок успіху та повертає невдалий код.

### Implementation for User Story 3

- [X] T035 [US3] Створити `src/main/java/com/eventrental/web/StaticHtmlGenerator.java`, який читає через той самий singleton `PositionStorageService`, що інжектується в `RentalRequest`, екранує лише HTML-текст клітинок за FR-015 і записує UTF-8 у `target/eventrental.html`.
- [X] T036 [US3] Оновити `src/main/java/com/eventrental/demo/DemoApplication.java`, щоб після предметного demo-прогону читати позиції, створювати порожню таблицю для порожнього набору й обривати HTML-побудову при помилці читання.
- [X] T037 [US3] Оновити `src/main/java/com/eventrental/Main.java`, обробляючи помилки відкриття БД, читання, генерації та закриття спільного `Connection` як українські `ВІДМОВА: ...` рядки, пропускаючи рядки успіху при невиконаній операції й повертаючи невдалий код процесу.
- [X] T038 [US3] Додати останні рядки успіху до консольного контракту в `src/main/java/com/eventrental/demo/DemoApplication.java`: `УСПІХ: Дані збережено у target/eventrental.db` і `УСПІХ: Вебсторінку створено: target/eventrental.html`.

**Checkpoint**: US3 незалежно перевіряє SQLite→HTML-потік, порожній набір, екранування, UTF-8 і точні фінальні рядки успіху.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Узгодити збірку, документацію, UML/CRC та повну перевірку артефактів.

- [X] T039 [P] Оновити Maven test runner `src/test/java/com/eventrental/tests/EventRentalTestRunner.java`, щоб через Maven test classpath послідовно запускав усі unit-, integration- та contract-перевірки й повертав нуль після успіху.
- [X] T040 [P] Оновити contract-перевірки в `src/test/java/com/eventrental/tests/contract/CliContractTest.java`, `src/test/java/com/eventrental/tests/contract/DemoConsoleContractTest.java` і `src/test/java/com/eventrental/tests/contract/DocumentationContractTest.java`.
- [X] T041 Оновити `README.md` для Maven-артефакту `eventrental`, вимоги JDK 21 або новішого та налаштованого `JAVA_HOME`, Windows-команди `chcp 65001`, команди `mvn clean compile exec:java`, тестової команди з test classpath і шляху `target/eventrental.html`.
- [X] T042 Узгоджено оновити копії діаграми класів `docs/class.mmd` і `docs/class-diagram.md`: показати `EventRentalModule extends AbstractModule`, зв'язок `PositionStorageService` → `SQLitePositionStorageService`, singleton `Connection` через `@Provides`, `RentalRequest` з `@Inject`-конструктором, фабричний ланцюжок і повний перелік композицій/агрегацій із FR-004.
- [X] T043 Узгоджено оновити копії діаграми послідовності `docs/sequence.mmd` і `docs/sequence-diagram.md`: відобразити `Guice.createInjector`, конфігурацію `configure`/`bind`, надання `Connection` через `@Provides`, `createChildInjector` із runtime-`Event`, `getInstance(RentalRequest.class)` та constructor injection, збереження, читання тим самим сервісом і генерацію HTML.
- [X] T044 Оновити обидві копії CRC-карток `docs/crc-cards.md` і `docs/crc.xlsx`, узгодивши відповідальності модулю, фабрики, абстракцій у `service`, SQLite-сервісу, `RentalRequest` і `StaticHtmlGenerator`.
- [X] T045 Оновити `specs/003-maven-guice-sqlite/quickstart.md` для фактичних Maven-команд і перевірки бази, повторного запуску, HTML і навмисної відмови.
- [X] T046 Виконати `mvn clean compile exec:java` і підтвердити одночасну появу `target/eventrental.db` та `target/eventrental.html`, однаковий singleton-сервіс для запису/читання, закриття спільного `Connection` після запуску й незмінність наявних українських предметних повідомлень.
- [X] T047 Виконати `mvn test-compile exec:java -Dexec.mainClass=com.eventrental.tests.EventRentalTestRunner -Dexec.classpathScope=test` і усунути невдалі unit-, integration- або contract-перевірки.
- [X] T048 Повторити demo-команду без `mvn clean`, перевірити, що вся таблиця `request_positions` очищується на початку запуску та після нього містить лише актуальний набір.
- [X] T049 Перевірити у UTF-8 базу, HTML і консольний контракт, а також точне екранування `&`, `<`, `>`, `"`, `'` як HTML-тексту п'яти клітинок `target/eventrental.html`.

**Checkpoint**: Maven-збірка, усі тести, артефакти БД/HTML та документація узгоджені й перевірені.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Без залежностей; може початися одразу.
- **Foundational (Phase 2)**: Залежить від завершення Phase 1; блокує всі сценарії користувача.
- **User Stories (Phase 3+)**: Усі залежать від Foundational; після цього US1 і US2 мають спільну базу, а US3 додає читання й генерацію HTML.
- **Polish (Final Phase)**: Залежить від завершення всіх потрібних сценаріїв.

### User Story Dependencies

- **US1 (P1)**: Після Foundational — може початися незалежно; її persistence-контракт є основою для US2 та US3.
- **US2 (P1)**: Після Foundational — залежить від інтерфейсу сховища US1-фази, але перевіряється окремо підробкою сховища.
- **US3 (P2)**: Після US1 або паралельно з US2 після готовності інтерфейсу сховища; залежить від повного читання позицій і demo-інтеграції.

### Within Each User Story

- Тести пишуться перед реалізаційними завданнями і мають спочатку падати.
- Моделі та контракти даних перед SQLite-сервісом.
- SQLite-сервіс і фабрика перед інтеграцією в RentalRequest.
- Основна реалізація перед консольним фінальним контрактом.
- Сценарій завершується checkpoint-перевіркою до переходу до наступного.

---

## Parallel Opportunities

- Усі Setup-завдання з [P] можуть виконуватися окремими файлами після створення `pom.xml`.
- У Phase 2 інтерфейс сховища, Guice-модуль і фабрика позначені як окремі файли та можуть розроблятися паралельно після затвердження контрактів.
- Тестові завдання кожної історії з [P] можуть виконуватися паралельно.
- Різні сценарії можуть виконуватися паралельними гілками після завершення Foundational.
- У Polish завдання документації, README та UML/CRC можна виконувати паралельно до фінальної перевірки збірки.

## Parallel Example: User Story 1

```bash
Task: "T015 Unit-перевірка відмови запису в RentalRequestTest"
Task: "T016 Unit-перевірка п'яти атрибутів у RequestPositionTest"
Task: "T017 SQLite schema integration test"
Task: "T018 Повторний demo-run integration test"
Task: "T019 Contract-перевірка відмови запису"
```

## Parallel Example: User Story 2

```bash
Task: "T024 GuiceFactoryIntegrationTest"
Task: "T025 DocumentationContractTest без AssistedInject"
Task: "T026 Перевірка module bindings та Connection provider"
```

## Parallel Example: User Story 3

```bash
Task: "T031 HtmlGeneratorIntegrationTest"
Task: "T032 HtmlGeneratorTest UTF-8 та екранування"
Task: "T033 CliContractTest фінальних рядків"
Task: "T034 Integration-тест помилок читання та генерації"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1: Setup.
2. Завершити Phase 2: Foundational.
3. Завершити Phase 3: User Story 1.
4. Запустити SQLite-перевірку окремо та перевірити повторний demo-запуск.
5. Зупинитися для MVP-валідації, перш ніж інтегрувати HTML.

### Incremental Delivery

1. Завершити Setup + Foundational → готова Maven/Guice/SQLite основа.
2. Додати US1 → перевірити БД і відмову запису незалежно.
3. Додати US2 → перевірити повний Guice-композиційний ланцюжок.
4. Додати US3 → перевірити HTML і фінальні консольні рядки.
5. Завершити Polish → запустити повний Maven test runner і quickstart-перевірки.

### Parallel Team Strategy

1. Команда разом завершує Setup і Foundational.
2. Після Foundational:
   - Розробник A: US1 SQLite persistence.
   - Розробник B: US2 Guice factory.
   - Розробник C: US3 HTML, паралельно з контрактами після готовності сховища.
3. Усі сценарії інтегруються у спільному demo-потоку перед Polish.

---

## Notes

- Позначка `[P]` означає окремі файли або роботу без залежностей від незавершених завдань.
- Позначка `[Story]` зіставляє завдання з конкретним сценарієм для трасованості.
- Кожне завдання має точний шлях і перевірюваний результат.
- Тестові завдання мають бути виконані до відповідної реалізації та спочатку падати.

## Phase 7: Convergence

- [X] T050 Узгодити друк фінальних рядків успіху БД/HTML із закриттям спільного SQLite Connection: при помилці закриття не друкувати їх і завершувати процес ненульовим кодом per FR-019 (partial)
- [X] T051 У `src/main/java/com/eventrental/Main.java` розгортати `ProvisionException` до початкової причини, щоб помилка відкриття БД друкувалася одним коротким українським рядком `ВІДМОВА: Не вдалося відкрити SQLite: <причина>` замість багаторядкового звіту Guice; додати перевірку в `src/test/java/com/eventrental/tests/contract/DemoConsoleContractTest.java` per FR-019 (partial)
- [X] T052 У `src/main/java/com/eventrental/Main.java` не втрачати ненульовий код завершення: виклик `closeConnection` у `finally` перезаписує `exitCode = 1` нулем після помилки відкриття БД, збереження, читання або HTML; додати регресійну перевірку в `src/test/java/com/eventrental/MainFailureContractTest.java` per FR-019

## Phase 8: Convergence

- [X] T053 У `src/main/java/com/eventrental/cli/ConsoleApplication.java` виводити помилки збереження позиції у форматі `ВІДМОВА: Не вдалося зберегти позицію заявки: <коротка причина>`; додати контрактний тест CLI per FR-019 (partial)

## Phase 9: Convergence

- [X] T054 Пов'язати успішне завершення `src/main/java/com/eventrental/Main.java` з повним успішним проходженням `DemoApplication.run()`: після невдалого створення заявки або комплектування не друкувати рядки успіху БД/HTML і завершуватися ненульовим кодом; додати регресійну контрактну перевірку per FR-019 (partial)
