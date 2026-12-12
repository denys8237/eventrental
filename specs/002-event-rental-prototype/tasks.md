# Tasks: Імітаційний прототип прокату обладнання

**Input**: Design documents from `/specs/002-event-rental-prototype/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/, quickstart.md

**Tests**: Тестові завдання включені, оскільки планом передбачені unit-, integration- та contract-перевірки.

**Organization**: Завдання згруповано за сценаріями користувача, щоб кожну історію можна було реалізувати й перевірити окремо.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Завдання паралельне — використовує інші файли або не залежить від незавершених завдань.
- **[Story]**: Мітка сценарію користувача у форматі US1, US2, US3 або US4.
- Кожне завдання містить точний шлях до файлу.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Підготовка наявної Java-збірки до реалізації демо-прототипу.

- [x] T001 Перевірити й за потреби доповнити структуру каталогів `src/com/eventrental/`, `tests/unit/`, `tests/integration/`, `tests/contract/` і `docs/` відповідно до plan.md у `specs/002-event-rental-prototype/plan.md`.
- [x] T002 [P] Оновити початковий каталог у `src/com/eventrental/demo/DemoData.java`, щоб він містив лише тип `LIGHT` з одиницями `LIGHT-001`, `LIGHT-002`, `LIGHT-003`.
- [x] T003 [P] Додати клас координатора безінтерактивного сценарію `src/com/eventrental/demo/DemoApplication.java` із конструкторами залежностей через наявні репозиторії та сервіси.
- [x] T004 Перевірити й за потреби узгодити точку входу `src/com/eventrental/Main.java`, щоб запуск без аргументів вибирав безінтерактивний demo-режим без читання `System.in`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Спільна предметна інфраструктура, яка має бути готова до всіх сценаріїв користувача.

**⚠️ CRITICAL**: Жодна фаза сценарію не може початися до завершення цих завдань.

- [x] T005 Перевірити й доповнити моделі заявок і позицій у `src/com/eventrental/model/RentalRequest.java` та `src/com/eventrental/model/RequestPosition.java`, щоб demo-дата була майбутньою, а позиція підтримувала правила `LIGHT = 2`.
- [x] T006 Перевірити й доповнити моделі конкретних одиниць у `src/com/eventrental/model/Equipment.java`, `src/com/eventrental/model/EquipmentItem.java` та `src/com/eventrental/model/EquipmentItemStatus.java`, забезпечивши єдині ідентифікатори трьох одиниць і стани доступний/зарезервований/пошкоджений.
- [x] T007 Перевірити машину станів у `src/com/eventrental/state/RentalRequestState.java` та реалізаціях у `src/com/eventrental/state/NewState.java`, `src/com/eventrental/state/EquipmentSetReadyState.java`, `src/com/eventrental/state/InstallationState.java`, `src/com/eventrental/state/AwaitingInspectionState.java` і `src/com/eventrental/state/CompletedState.java`, щоб дозволені переходи були строго `NEW -> EQUIPMENT_SET_READY -> INSTALLATION_IN_PROGRESS -> AWAITING_INSPECTION -> COMPLETED`.
- [x] T008 Перевірити й доповнити інтерфейс результату операції в `src/com/eventrental/service/OperationResult.java`, щоб успіх і невдача завжди повернали відповідні українські пояснення без неявного успіху.
- [x] T009 Перевірити зв'язування репозиторіїв у `src/com/eventrental/repository/InMemoryRentalRepository.java` та `src/com/eventrental/repository/EquipmentRepository.java`, щоб усі demo-сутності зберігалися лише в пам'яті процесу.

**Checkpoint**: Основа готова; усі сценарії користувача можуть отримувати спільні моделі, стани й репозиторії.

---

## Phase 3: User Story 1 - Подання заявки організатором (Priority: P1) 🎯 MVP

**Goal**: Автоматично створити майбутню demo-заявку, додати позицію `LIGHT = 2` і вивести український результат зі статусом `NEW`.

**Independent Test**: Запустити demo без аргументів і вводу; перевірити показаний ID заявлянки, майбутню дату, позицію `LIGHT = 2` і початковий статус `NEW`.

### Tests for User Story 1

- [x] T010 [P] [US1] Додати unit-перевірку початкових даних у `tests/unit/DemoDataTest.java`: має бути лише тип `LIGHT`, рівно три одиниці `LIGHT-001`, `LIGHT-002`, `LIGHT-003`.
- [x] T011 [P] [US1] Додати unit-перевірку майбутньої demo-дати та позиції у `tests/unit/DemoRequestTest.java`: дата має дорівнювати наступному локальному календарному дню, організатор має називатися «Організатор демо», позиція — `LIGHT = 2`.
- [x] T012 [P] [US1] Додати перевірку тексту створення заявки у `tests/contract/DemoConsoleContractTest.java`: вивід має містити ID заявлянки, `LIGHT = 2` і стан `NEW`.

### Implementation for User Story 1

- [x] T013 [P] [US1] Доповнити фабрику початкових даних у `src/com/eventrental/demo/DemoData.java`, щоб створювати майбутній захід та тип/позицію демо-заявки без зовнішнього вводу.
- [x] T014 [US1] Доповнити сценарій у `src/com/eventrental/demo/DemoApplication.java`, викликаючи `Organizer.createRequest(...)` і `Organizer.addPosition(request, "LIGHT", 2)`, а потім друкуючи ID заявки, кількість і стан `NEW`.
- [x] T015 [US1] За потреби розширити `src/com/eventrental/service/RentalRequestService.java`, щоб створення й додавання позиції демонстрували зрозумілі українські успіхи й відмови.
- [x] T016 [US1] Підключити створення demo-заявки до `src/com/eventrental/Main.java` і переконатися, що застосунок не створює інтерактивний `Scanner` у головному demo-сценарії.

**Checkpoint**: Сценарій US1 самостійно перевіряє створення майбутньої заявки та позиції `LIGHT = 2`.

---

## Phase 4: User Story 2 - Перевірка доступності менеджером (Priority: P1)

**Goal**: Перевірити доступність і сформувати комплект точно з `LIGHT-001` і `LIGHT-002`, залишивши `LIGHT-003` доступною.

**Independent Test**: Запустити перевірку після створення заявки; підтвердити три доступні одиниці до резервування, комплект із двох конкретних одиниць і стан `EQUIPMENT_SET_READY`.

### Tests for User Story 2

- [x] T017 [P] [US2] Розширити unit-перевірку `tests/unit/AvailabilityServiceTest.java`: до резервування доступно три одиниці, після комплектування доступною лишається лише `LIGHT-003`.
- [x] T018 [P] [US2] Додати unit-перевірку комплекту у `tests/unit/EquipmentSetServiceTest.java`: комплект містить лише `LIGHT-001`, `LIGHT-002` і має перейти до `EQUIPMENT_SET_READY`.
- [x] T019 [P] [US2] Додати unit-перевірку неуспішного комплектування у `tests/unit/EquipmentSetServiceTest.java`: недостатня повна кількість не може створити частковий комплект, зарезервувати одиницю або змінити стан із `NEW`.

### Implementation for User Story 2

- [x] T020 [P] [US2] Доповнити `src/com/eventrental/service/AvailabilityService.java` або `src/com/eventrental/service/InMemoryAvailabilityService.java`, щоб доступність рахувалася за датою, справністю й незавершеними заявками й одиниці сортувалися за зростанням ID.
- [x] T021 [US2] Доповнити `src/com/eventrental/service/EquipmentSetService.java`, щоб комплект формувався в порядку `LIGHT-001`, `LIGHT-002`; повне невдале призначення повинно відкочувати всі тимчасові резерви й залишати стан `NEW`.
- [x] T022 [US2] Доповнити `src/com/eventrental/demo/DemoApplication.java`, щоб викликати перевірку і комплектування через `RentalManager`, друкувати кількість доступного обладнання, склад комплекту, відмову та стан заявки.
- [x] T023 [US2] Додати перевірку відсутності дублювання одиниці в комплекті в `src/com/eventrental/model/EquipmentSet.java` та очікувану українську відмову в `src/com/eventrental/service/EquipmentSetService.java`.

**Checkpoint**: Сценарій US2 самостійно перевіряє availability, детермінований комплект і атомарну відмову без часткового резервування.

---

## Phase 5: User Story 3 - Монтаж і демонтаж монтажником (Priority: P2)

**Goal**: Послідовно виконати монтаж і демонтаж і окремо продемонструвати відмову монтажу в стані `NEW`.

**Independent Test**: Після сформованого комплекту показати переходи в `INSTALLATION_IN_PROGRESS` і `AWAITING_INSPECTION`; окрема контрольна заявка має залишити `NEW` після відхилення початку монтажу.

### Tests for User Story 3

- [x] T024 [P] [US3] Розширити unit-перевірку `tests/unit/RentalRequestStateTest.java`: дозволено ланцюжок переходів до `AWAITING_INSPECTION`, а повторна або недопустима спроба не змінює поточний стан.
- [x] T025 [P] [US3] Додати unit-перевірку відхиленого монтажу до комплектування в `tests/unit/RentalRequestStateTest.java` або `tests/unit/DemoRequestTest.java`: контрольна заявка лишається в `NEW`.
- [x] T026 [P] [US3] Додати integration-перевірку монтажу й демонтажу у `tests/integration/EventRentalIntegrationTest.java`: послідовно очікувати `INSTALLATION_IN_PROGRESS` і `AWAITING_INSPECTION`.

### Implementation for User Story 3

- [x] T027 [P] [US3] Доповнити `src/com/eventrental/service/InstallationService.java`, щоб кожна операція перевіряла поточний стан і повертаала невдачу без зміни стану для недопустимого переходу.
- [x] T028 [US3] Доповнити `src/com/eventrental/demo/DemoApplication.java`, щоб спочатку перевірити окрему контрольну заявку у `NEW`, викликати `Installer.startInstallation(invalidRequest)` і показати українську відмову зі збереженим `NEW`.
- [x] T029 [US3] Доповнити основну послідовність у `src/com/eventrental/demo/DemoApplication.java`, викликаючи `Installer.startInstallation(request)`, `completeInstallation(request)` і `startDismantling(request)` та друкуючи кожен стан.

**Checkpoint**: Сценарій US3 самостійно демонструє допустимі переходи монтажу/демонтажу та ізольовану відмову для контрольної заявки.

---

## Phase 6: User Story 4 - Фіксація пошкоджень після повернення (Priority: P2)

**Goal**: Зареєструвати пошкодження `LIGHT-002`, перевірити обидві одиниці комплекту й завершити повернення в `COMPLETED`.

**Independent Test**: Після демонтажу перевірити звіт для `LIGHT-002` з описом «Подряпина корпусу», справний результат для `LIGHT-001`, відмову неповної перевірки та фінальний `COMPLETED`.

### Tests for User Story 4

- [x] T030 [P] [US4] Розширити unit-перевірку `tests/unit/DamageServiceTest.java`: пошкодження прив'язане до заявки й одиниці `LIGHT-002`, опис не порожній і дорівнює «Подряпина корпусу».
- [x] T031 [P] [US4] Додати unit-перевірки повної перевірки комплекту в `tests/unit/DamageServiceTest.java` або `tests/unit/EquipmentSetServiceTest.java`: `LIGHT-001` — справна, `LIGHT-002` — пошкоджена; повторний або неповний результат не завершує повернення.
- [x] T032 [P] [US4] Додати integration-перевірку повного повернення в `tests/integration/EventRentalIntegrationTest.java`: стан основної заявки стає `COMPLETED`, а `LIGHT-003` не перевіряється й не входить до комплекту.

### Implementation for User Story 4

- [x] T033 [P] [US4] Доповнити `src/com/eventrental/model/DamageReport.java` і `src/com/eventrental/model/ReturnInspection.java`, щоб звіт містив ID заявки й ID одиниці з комплекту, опис не був порожнім, а один результат перевірки був рівно для кожної одиниці.
- [x] T034 [US4] Доповнити `src/com/eventrental/service/DamageService.java`, щоб заборонити пошкодження одиниці поза комплектом, повторний результат й порожній опис, а також позначати тільки одну перевірку для кожної одиниці.
- [x] T035 [US4] Доповнити `src/com/eventrental/service/EquipmentSetService.java`, щоб `completeReturn(request)` перевіряв наявність рівно одного справного або пошкодженого результату для кожної одиниці комплекту перед переходом у `COMPLETED`.
- [x] T036 [US4] Доповнити `src/com/eventrental/demo/DemoApplication.java`, щоб зареєструвати пошкодження `LIGHT-002` описом «Подряпина корпусу», позначити `LIGHT-001` справною, показати перевірку обох одиниць і викликати завершення повернення.
- [x] T037 [US4] Додати повний безінтерактивний contract-вихід у `tests/contract/DemoConsoleContractTest.java`: перевірити всі обов'язкові українські кроки, очікувані ID і фінальний ланцюжок станів.

**Checkpoint**: Сценарій US4 самостійно перевіряє пошкодження, повноту inspection і завершення повернення.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Узгодити консольний контракт, документацію, UTF-8 і весь test runner.

- [x] T038 [P] Оновити contract-клас `tests/contract/CliContractTest.java` для перевірки українських успіхів, відмов і чітких OperationResult без стандартного вводу.
- [x] T039 [P] Оновити `tests/unit/RentalRequestTest.java`, `tests/unit/RequestPositionTest.java` і додаткові model-тести для майбутньої дати, правил позиції й ідентифікаторів комплекту.
- [x] T040 Додати повний виклик demo-контролера до `tests/integration/EventRentalIntegrationTest.java` і вимагати очікуваний ланцюжок `NEW -> EQUIPMENT_SET_READY -> INSTALLATION_IN_PROGRESS -> AWAITING_INSPECTION -> COMPLETED`.
- [x] T041 Оновити `tests/EventRentalTestRunner.java`, щоб усі unit-, integration- та contract-перевірки виконувалися без сторонніх бібліотек і завершувалися рядком `Усі тестові сценарії пройдені успішно.`.
- [x] T042 [P] Оновити `docs/usecase.puml`, `docs/class.mmd`, `docs/sequence.mmd` та `docs/state.mmd`, відобразивши demo-ролі, комплект, пошкодження, повний цикл і відхилений монтаж до комплектування.
- [x] T043 [P] Оновити `docs/crc.xlsx`, узгодивши відповідальності DemoApplication, DemoData, рольових класів, сервісів, репозиторіїв і станів із фактичним кодом.
- [x] T044 Оновити `README.md` з описом прототипу та командами компіляції й запуску для Windows (`chcp 65001`, `javac -encoding UTF-8`) і Linux/macOS.
- [x] T045 Перевірити й уточнити `specs/002-event-rental-prototype/quickstart.md` відповідно до фактичного demo-виводу та команди запуску тестів.
- [x] T046 Виконати повну збірку Java з кореня репозиторію та запустити `EventRentalTestRunner`; усунути невідповідне UTF-8 чи невдалий контракт. Для Windows і Linux/macOS використовувати окремі команди `javac -encoding UTF-8 -d out` із шляхами пакетів, задокументовані в `README.md`.

- [x] T047 Узгодити `docs/state.mmd` із `RentalRequestStatus` і FR-ланцюжком: видалити або пояснити позастандартні стани `REJECTED` і `INSTALLED`, не використовуючи їх як стани заявки; відмову комплектування показати як залишення в `NEW`, а демонтаж після завершення монтажу відобразити переходом до `AWAITING_INSPECTION`.
- [x] T048 Синхронізувати Markdown-версії UML із вихідними діаграмами: зробити блоки Mermaid у `docs/class-diagram.md`, `docs/sequence-diagram.md` і `docs/state-diagram.md` ідентичними відповідно вмісту `docs/class.mmd`, `docs/sequence.mmd` і оновленого `docs/state.mmd`.
- [x] T049 Перевірити відповідність Markdown-описів джерельним артефактам: звірити `docs/use-case-diagram.md` із `docs/usecase.puml`, а `docs/crc-cards.md` із `docs/crc.xlsx`; усунути розбіжності в ролях, use case-ах, відповідальностях і взаємодіях.
- [x] T050 Додати перевірку SC-004 у `tests/contract/CliContractTest.java` або окрему documentation-contract перевірку: порівняти імена класів і методів у коді, `.mmd`/`.puml`, CRC-картках і Markdown-версіях; зафіксувати невідповідність як невдалий тест.
- [x] T051 Додати явну перевірку-примітку FR-022 у `tests/contract/DemoConsoleContractTest.java` або тестовий runner: для трьох одиниць не перевіряти жодного порогу швидкодії чи пропускної здатності та завершуватися лише перевірками функціональної поведінки.
- [x] T052 Закріпити в `tests/contract/DemoConsoleContractTest.java` і `specs/002-event-rental-prototype/contracts/demo-console.md` повний контракт тексту: успіх лише з префікса `УСПІХ:`, відмова лише з префікса `ВІДМОВА:` і обов'язковими дією, причиною та наслідком для стану чи резерву.
- [x] T053 Додати в `specs/002-event-rental-prototype/data-model.md` явне розмежування fixed demo-обмежень та загальної предметної логіки та перевірити, що моделі і сервісні правила не жорстко прив'язують загальний каталог лише до одного типу або однієї заявки поза demo-фабрикою.
- [x] T054 Переглянути повтори початкового каталогу, комплекту й пошкодження у `specs/002-event-rental-prototype/spec.md`: зберегти одні й ті самі точні значення для traceability, не вводити додаткові варіанти та посилатися на єдиний source of truth у вимогах і критерії успіху.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Не має зовнішніх залежностей; може початися одразу.
- **Foundational (Phase 2)**: Залежить від завершення Phase 1 і блокує всі user stories.
- **User Stories (Phase 3–6)**: Після Phase 2 можуть виконуватися послідовно за P1→P1→P2→P2 або паралельно окремими командами.
- **Polish (Phase 7)**: Залежить від завершення всіх бажаних user stories.

### User Story Dependencies

- **US1 (P1)**: Залежить лише від Foundation; є MVP і початковою точкою.
- **US2 (P1)**: Залежить від US1 для demo-заявки; перевірка набору може розроблятися окремо після Foundation.
- **US3 (P2)**: Залежить від US2 для сформованого комплекту та спільної машини станів.
- **US4 (P2)**: Залежить від US3 для стану `AWAITING_INSPECTION` і комплекту.

### Within Each User Story

- Тестові завдання спочатку мають показати дефект поточної реалізації або потенційну відсутність поведінки.
- Моделі й початкові дані перед сервісами.
- Сервісні зміни перед інтеграцією demo-контролера.
- Кожна фазу US завершується перевіркою її власного незалежного acceptance-критерію.

---

## Parallel Opportunities

- У Setup завдання T002 і T003 можуть виконуватися паралельно після визначення структури.
- У Foundation T005, T006 і T009 можуть виконуватися паралельно в різних файлах.
- У US1 тестові завдання T010–T012 паралельні, а T013 і T015 можуть розроблятися окремо.
- У US2 availability (T020) і data-set перевірки (T017–T019) можна виконувати окремими командами.
- У US3 unit-тести T024–T025 і тест integration T026 паралельні до змін сервісу T027.
- У US4 model/task T033 і unit-тести T030–T031 можуть розпочатися паралельно.
- Документація T042–T044 і тестовий runner T041 можуть виконуватися паралельно після перевірених поведінок.

---

## Parallel Example: User Story 2

```bash
Task: "T017 [P] [US2] Додати перевірку наявності у tests/unit/AvailabilityServiceTest.java"
Task: "T018 [P] [US2] Додати перевірку комплекту у tests/unit/EquipmentSetServiceTest.java"
Task: "T020 [P] [US2] Реалізувати availability у src/com/eventrental/service/InMemoryAvailabilityService.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1: Setup.
2. Завершити Phase 2: Foundational.
3. Завершити Phase 3: US1.
4. Запустити `DemoApplication` або відповідний contract-тест і перевірити demo-заявку самостійно.
5. Лише після перевірки продовжувати до US2–US4.

### Incremental Delivery

1. Завершити Setup і Foundation.
2. Додати US1 — перевірити створення заявки.
3. Додати US2 — перевірити availability і комплект.
4. Додати US3 — перевірити монтаж, демонтаж і відхилений перехід.
5. Додати US4 — перевірити пошкодження й повернення.
6. Завершити Polish і запустити повний runner.

### Parallel Team Strategy

1. Команда спільно завершує Setup і Foundation.
2. Після Foundation:
   - Розробник A працює над US1.
   - Розробник B працює над US2.
   - Розробник C працює над US3.
   - Розробник D готовить US4 і перевірки повернення.
3. Інтегрувати demo-контролер лише після перевірки кожної історії окремо.

---

## Notes

- `[P]` означає завдання в різних файлах без залежності від незавершеного завдання.
- `[USn]` використовується лише для завдань фаз User Story.
- Перед реалізацією кожного сценарію перевірити вихідне тіло тесту та вимоги spec.md.
- Не змінювати інтерактивне меню поза необхідністю; головний `Main` має запускати безінтерактивний сценарій.
- Не створювати БД, мережеві клієнти або конфігураційні фреймворки.

## Phase 8: Convergence

- [x] T055 Посилити перевірку майбутньої дати заявки в `src/com/eventrental/model/RentalRequest.java` per FR-014 (partial): дозволити створення заявки лише коли дата заходу суворо пізніше за поточну локальну календарну дату, зберігши demo-дату як наступний календарний день.
- [x] T056 Захистити атомарне формування комплекту в `src/com/eventrental/service/EquipmentSetService.java` per FR-018 (partial): дублювання позицій або одиниць не повинно кидати необроблений виняток, змінювати стан заявки або залишати тимчасово зарезервовані одиниці; помилка має повернутися як зрозуміла українська відмова.
