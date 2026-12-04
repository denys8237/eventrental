# Tasks: Система прокату обладнання EventRental

**Input**: Проєктні артефакти з `/specs/001-event-rental-system/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/cli-commands.md`

**Організація**: Завдання розбиті за етапами та фокусом навчальної реалізації. Кожен крок має конкретний файл і перевірюваний результат.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Завдання можна виконувати паралельно, якщо вони змінюють різні файли.
- **[Story]**: Позначення User Story використовується для етапів реалізації сценаріїв US1, US2 і US3.
- Завдання реалізації коду мають англійські назви класів, методів і змінних.

## Phase 1: Створення структури Java-проєкту

**Мета**: Підготувати мінімальний Java-проєкт із пакетами без сторонніх бібліотек.

- [x] T001 Створити кореневі каталоги `src/com/eventrental/`, `tests/` та `docs/` згідно зі структурою `specs/001-event-rental-system/plan.md`.
- [x] T002 Створити точку входу `src/com/eventrental/Main.java` з методом `main` і виводом привітального українського повідомлення.
- [x] T003 Створити пакети `model`, `role`, `repository`, `service`, `state`, `cli` та `demo` під `src/com/eventrental/`.
- [x] T004 Створити структури `tests/unit/`, `tests/integration/`, `tests/contract/` для майбутніх перевірок.
- [x] T005 Додати в `src/com/eventrental/demo/DemoData.java` початкові типи та одиниці обладнання для перевірки запуску без БД.
- [x] T006 Перевірити компіляцію порожнього каркасу командою `javac -d out $(find src -name '*.java')` або Windows-еквівалентом.

**Checkpoint**: Проєкт компілюється через Java 17 і має передбачену структуру пакетів.

## Phase 2: Створення інтерфейсів та абстрактних класів

**Мета**: Задати розширювані контракти та основи SOLID до реалізації предметної логіки.

- [x] T007 Створити абстрактний клас `RentalParticipant` у `src/com/eventrental/model/RentalParticipant.java` з англійськими полями `id` та `name` і методом отримання назви ролі.
- [x] T008 Створити інтерфейс `RentalRequestRepository` у `src/com/eventrental/repository/RentalRequestRepository.java` для пошуку, збереження та отримання заявок.
- [x] T009 Створити інтерфейс `EquipmentRepository` у `src/com/eventrental/repository/EquipmentRepository.java` для пошуку типів і конкретних одиниць обладнання.
- [x] T010 Створити інтерфейс `RentalRequestState` у `src/com/eventrental/state/RentalRequestState.java` для перевірки допустимості створення комплекту, монтажу, демонтажу та повернення.
- [x] T011 Створити інтерфейс сервісного рівня `AvailabilityService` у `src/com/eventrental/service/AvailabilityService.java` або абстрактний контракт перевірки доступності для залежності від конкретної реалізації.
- [x] T012 Створити загальний для сервісів простий контракт результату операції, наприклад `OperationResult` у `src/com/eventrental/service/OperationResult.java`, для успіху, помилки та зрозумілого українського повідомлення.
- [x] T013 Реалізувати in-memory-зберігання заявок і обладнання в `src/com/eventrental/repository/InMemoryRentalRepository.java`, підключивши обидва інтерфейси репозиторію.
- [x] T014 Передати репозиторії в конструктори сервісів замість створення їх усередині класів для підтримки Dependency Inversion.

**Checkpoint**: Проєкт містить абстракції репозиторію, ролей і стану; залежності передаються через конструктори.

## Phase 3: Реалізація заявок і позицій заявки для US1

**Мета**: Дати змогу Організатору створювати заявку зі списком позицій для майбутньої дати.

**Незалежна перевірка**: Створити тестову заявку на майбутню дату, перевірити номер і статус `NEW`, а потім відхилити минулу дату або порожній список позицій.

- [x] T015 [P] [US1] Створити enum `RentalRequestStatus` у `src/com/eventrental/model/RentalRequestStatus.java` зі станами `NEW`, `EQUIPMENT_SET_READY`, `INSTALLATION_IN_PROGRESS`, `AWAITING_INSPECTION` та `COMPLETED`.
- [x] T016 [P] [US1] Створити enum `EquipmentItemStatus` у `src/com/eventrental/model/EquipmentItemStatus.java` зі станами `AVAILABLE`, `RESERVED`, `IN_USE` та `DAMAGED`.
- [x] T017 [P] [US1] Створити сутність `Event` у `src/com/eventrental/model/Event.java`: поля `name`, `location` та `eventDate`; назва, локація й дата мають бути обов'язковими.
- [x] T018 [P] [US1] Створити сутність `Equipment` у `src/com/eventrental/model/Equipment.java`: поля `id`, `name`, `category` та список одиниць `items`.
- [x] T019 [P] [US1] Створити сутність `EquipmentItem` у `src/com/eventrental/model/EquipmentItem.java`: поле `itemId`, стан і необов'язковий зв'язок із пошкодженням.
- [x] T020 [US1] Створити сутність `RequestPosition` у `src/com/eventrental/model/RequestPosition.java`:` поле `equipment`, кількість `requestedQuantity` і статус доступності.
- [x] T021 [US1] Створити сутність `EquipmentSet` у `src/com/eventrental/model/EquipmentSet.java`, що містить заявку та конкретний список одиниць.
- [x] T022 [US1] Створити сутність `RentalRequest` у `src/com/eventrental/model/RentalRequest.java` з номером `id`, датою, `Event`, списком `RequestPosition`, комплектом, статусом і об'єктом стану.
- [x] T023 [US1] Реалізувати валідацію `RentalRequest`: дата не може бути минулою, а список позицій не може бути порожнім.
- [x] T024 [US1] Реалізувати клас `Organizer` у `src/com/eventrental/role/Organizer.java` як підклас `RentalParticipant`, що викликає сервіс створення заявки.
- [x] T025 [US1] Реалізувати `RentalRequestService` у `src/com/eventrental/service/RentalRequestService.java` для створення заявки, додавання позицій у стані `NEW` і пошуку заявки за номером.
- [x] T026 [US1] Реалізувати у CLI команди `CREATE_REQUEST` та `ADD_REQUEST_POSITION` згідно з `specs/001-event-rental-system/contracts/cli-commands.md`.
- [x] T027 [US1] Додати перевірку невідомого типу обладнання та кількості, меншу за один, без зміни стану заявки.

**Checkpoint**: US1 створює коректну заявку та відхиляє некоректні дані у консольному сценарії.

## Phase 4: Перевірка доступності та формування комплекту для US1

**Мета**: Реалізувати перевірку окремих одиниць і формування комплекту Менеджером.

**Незалежна перевірка**: Для заявок із достатньою й недостатньою кількістю перевірити доступність, конфлікт одиниць і неможливість комплектування за браком позиції.

- [x] T028 [P] [US1] Реалізувати клас перевірки доступності `InMemoryAvailabilityService` у `src/com/eventrental/service/AvailabilityService.java` для перекриваючих дат заявок.
- [x] T029 [US1] Реалізувати метод перевірки кожної `RequestPosition`: доступна кількість, часткова доступність або повна відсутність.
- [x] T030 [US1] Заборонити резервування пошкодженої одиниці та одиниці, яка вже зарезервована іншою заявкою на ту саму дату.
- [x] T031 [US1] Реалізувати `EquipmentSetService` у `src/com/eventrental/service/EquipmentSetService.java` для призначення конкретних одиниць і створення `EquipmentSet`.
- [x] T032 [US1] Реалізувати у формуванні комплекту строгий стан `NEW` і вимогу повної доступності усіх позицій.
- [x] T033 [US1] Реалізувати клас `RentalManager` у `src/com/eventrental/role/RentalManager.java` як підклас `RentalParticipant` для перевірки доступності й формування комплекту.
- [x] T034 [US1] Реалізувати у CLI команди `CHECK_AVAILABILITY` та `FORM_EQUIPMENT_SET` з українськими повідомленнями.
- [x] T035 [US1] Зберігати конкретні одиниці комплекту та переходити заявки зі `NEW` у `EQUIPMENT_SET_READY` лише після успішного комплектування.

**Checkpoint**: US1 повністю працює від створення заявки до сформованого комплекту.

## Phase 5: Монтаж, демонтаж і фіксація пошкоджень для US2/US3

**Мета**: Реалізувати життєвий цикл монтажу, демонтажу та повернення.

**Незалежна перевірка**: Перевірити послідовність станів, заборону недопустимих переходів і прив'язку пошкодження до конкретної одиниці.

- [x] T036 [P] [US2] Створити класи станів `NewState`, `EquipmentSetReadyState`, `InstallationState`, `AwaitingInspectionState` та `CompletedState` у `src/com/eventrental/state/`.
- [x] T037 [P] [US2] Реалізувати допустимі переходи `NEW → EQUIPMENT_SET_READY`, `EQUIPMENT_SET_READY → INSTALLATION_IN_PROGRESS`, `INSTALLATION_IN_PROGRESS → AWAITING_INSPECTION` та `AWAITING_INSPECTION → COMPLETED`.
- [x] T038 [US2] Заборонити повторні або недозволені переходи через поточний об'єкт стану заявки без зміни поточного стану.
- [x] T039 [US2] Реалізувати клас `Installer` у `src/com/eventrental/role/Installer.java` як підклас `RentalParticipant`.
- [x] T040 [US2] Реалізувати `InstallationService` у `src/com/eventrental/service/InstallationService.java` з методами `startInstallation`, `completeInstallation` та `startDismantling`.
- [x] T041 [US2] Реалізувати у CLI команди `START_INSTALLATION`, `COMPLETE_INSTALLATION` та `START_DISMANTLING`.
- [x] T042 [P] [US3] Створити сутність `DamageReport` у `src/com/eventrental/model/DamageReport.java` з полями `id`, заявка, одиниця, не порожній `description` та час повідомлення.
- [x] T043 [US3] Реалізувати `DamageService` у `src/com/eventrental/service/DamageService.java` для перевірки належності одиниці заявці та запису пошкодження.
- [x] T044 [US3] У `RentalManager.completeReturn` перевірити всі одиниці комплекту та дозволити статус `COMPLETED` лише після завершення перевірки.
- [x] T045 [US3] Перевірити справні одиниці перед повторною доступністю і перевести пошкоджену одиницю у стан `DAMAGED` назавжди в межах поточного запуску.
- [x] T046 [US3] Реалізувати у CLI команди `REPORT_DAMAGE` та `COMPLETE_RETURN` за контрактом із `specs/001-event-rental-system/contracts/cli-commands.md`.

**Checkpoint**: Повний lifecycle заявки працює від монтажу до перевірки повернення й завершення.

## Phase 6: Інтеграція консольного застосунку

**Мета**: Об'єднати ролі та use cases в простий текстовий інтерфейс.

- [x] T047 Реалізувати `ConsoleInput` у `src/com/eventrental/cli/ConsoleInput.java` для читання текстових значень і базової обробки некоректного вводу.
- [x] T048 Реалізувати `ConsoleApplication` у `src/com/eventrental/cli/ConsoleApplication.java` з вибором ролі та меню відповідно до контракту CLI.
- [x] T049 Підключити у `Main.java` створення репозиторію в пам'яті, демоданих, сервісів та запуск `ConsoleApplication`.
- [x] T050 Додати у всі користувацькі команди зрозумілі українські повідомлення про успіх або причину відмови.
- [x] T051 Забезпечити, щоб помилкова операція не змінювала поточний стан заявки або одиниці.

**Checkpoint**: Через командний рядок можна пройти повний сценарій усіх трьох ролей.

## Phase 7: UML-діаграми

**Мета**: Створити п'ять узгоджених артефактів UML і CRC-документації в папці `docs/`.

- [x] T052 [P] Створити `docs/use-case-diagram.md` із акторами `Organizer`, `RentalManager`, `Installer` і use cases заявки, доступності, комплекту, монтажу, демонтажу та пошкоджень.
- [x] T053 [P] Створити `docs/class-diagram.md` у Mermaid із пакетами, сутностями, інтерфейсами репозиторію, ролями, сервісами й стани.
- [x] T054 [P] Створити `docs/sequence-diagram.md` з окремими послідовностями створення/комплектування заявки, монтажу/демонтажу та реєстрації пошкодження.
- [x] T055 [P] Створити `docs/state-diagram.md` для життєвого циклу заявки та окремо для станів `EquipmentItemStatus`.
- [x] T056 Перевірити імена акторів, сутностей і сервісів у діаграмах проти Java-класів у плані та моделі даних.

**Checkpoint**: UML-діаграми відповідають реалізованій структурі і всім основним сценаріям.

## Phase 8: CRC-картки

**Мета**: Пояснити відповідальність і взаємодію ключових класів простою документацією.

- [x] T057 [P] Створити CRC-картки для `RentalRequest`, `RequestPosition`, `EquipmentSet` у `docs/crc-cards.md`.
- [x] T058 [P] Додати CRC-картки для `Organizer`, `RentalManager`, `Installer` і пояснити, які use cases викликає кожна роль.
- [x] T059 [P] Додати CRC-картки для `AvailabilityService`, `EquipmentSetService`, `InstallationService`, `DamageService` і репозиторіїв.
- [x] T060 Перевірити, що в колонках Collaborators карток немає зовнішніх бібліотек або БД і лишається тільки предметна взаємодія.

**Checkpoint**: CRC-картки охоплюють всі ключові сутності й відображають реальні співпрацівники класів.

## Phase 9: Перевірка SOLID і тестування

**Мета**: Перевірити вимоги, дизайн і основні сценарії за допомогою тестів і ручної перевірки.

- [x] T061 Створити тестові класи для `RentalRequest` і `RequestPosition` у `tests/unit/`: майбутня дата, порожній список і кількість, менша за один.
- [x] T062 Створити тест доступності в `tests/unit/AvailabilityServiceTest.java`: конфлікт однакової одиниці, пошкоджена одиниця і достатня кількість.
- [x] T063 Створити тест комплектування в `tests/unit/EquipmentSetServiceTest.java`: повний комплект успішно, неповний комплект відхилено.
- [x] T064 Створити тести життєвого циклу в `tests/unit/RentalRequestStateTest.java` для допустимих і недопустимих переходів.
- [x] T065 Створити тест пошкодження в `tests/unit/DamageServiceTest.java`: валідний опис зберігається, порожній опис відхиляється, одиниця стає `DAMAGED`.
- [x] T066 Створити інтеграційний тест повного сценарію в `tests/integration/EventRentalFlowTest.java`: заявка → комплект → монтаж → демонтаж → повернення.
- [x] T067 Створити contract-тест CLI у `tests/contract/CliContractTest.java` за командами з `specs/001-event-rental-system/contracts/cli-commands.md`.
- [x] T068 Перевірити SRP: кожен клас повинен мати одну основну відповідальність; виділити змішані методи в окремий сервіс або клас.
- [x] T069 Перевірити OCP: додати новий стан або репозиторій без зміни існуючого сервісу через реалізацію інтерфейсу.
- [x] T070 Перевірити LSP і ISP: кожна реалізація може замінити контракт, а репозиторійні інтерфейси містять лише потрібні методи.
- [x] T071 Перевірити DIP: сервісні класи залежать від інтерфейсів репозиторію, а конкретне in-memory-сховище передається через конструктор.
- [x] T072 Запустити повну компіляцію та всі тестові класи; виправити будь-які помилки доти, доки класи не компілюються й основні сценарії не проходять.
- [x] T073 Перевірити повний `quickstart.md` сценарій і порівняти реальну консольну поведінку із очікуваними результатами.
- [x] T074 Порівняти реалізовані класи й `spec.md`: жодна вимога FR-001–FR-017 не повинна залишитися без реалізації або документації.

**Checkpoint**: Проєкт компілюється, проходить тестові сценарії і показує дотримання SOLID-обґрунтувань.

## Dependencies & Execution Order

- **Phase 1** не залежить від попередніх робіт і запускається одразу.
- **Phase 2** залежить від завершення Phase 1 і є блокуючою перед усіма сценаріями.
- **Phase 3 та 4** разом реалізують US1 і є MVP-сценарієм.
- **Phase 5** залежить від моделей і станів Phase 2–4: US2 і US3 реалізуються після формування комплекту.
- **Phase 6** інтегрує вже готові use cases і залежить від Phase 3–5.
- **Phase 7–8** можна виконувати паралельно після стабілізації назв класів у коді або в межах Phase 6–9.
- **Phase 9** є останньою перевіркою і залежить від усіх попередніх етапів.

## Parallel Example: US1 — заявки та комплект

```text
T015–T019: Створити незалежні enum-и та моделі предметної області.
T028–T031: Після появи репозиторію реалізувати перевірку доступності й комплектування.
T052–T055: Паралельно оновлювати UML після завершення назв Java-класів.
```

## Implementation Strategy

### Мінімальний MVP

1. Завершити Phase 1–2.
2. Завершити Phase 3–4.
3. Перевірити заявка → перевірка доступності → комплект.
4. Тільки після перевірки MVP переходити до монтажу, пошкоджень і UML.

### Покрокова доставка

1. Створити каркас і контракти.
2. Додати US1 і продемонструвати MVP.
3. Додати US2 монтаж і демонтаж.
4. Додати US3 пошкодження та завершення повернення.
5. Додати CLI, UML, CRC-картки і остаточні тестові перевірки.

## Notes

- [P] позначає завдання для різних файлів без взаємних залежностей у поточному кроці.
- [Story] обов'язково присутній для завдань сценаріїв US1, US2 і US3.
- Кожне завдання містить конкретний файл або перевірюваний результат.
- Порядок виконання слід тримати в порядку номерів T001–T074.

## Phase 10: Convergence

- [x] T075 Уніфікувати ієрархію акторів у `src/com/eventrental/model/Actor.java`, `src/com/eventrental/model/RentalParticipant.java` та ролях `Organizer`, `RentalManager`, `Installer`: план має узгоджено називати спільного предка `RentalParticipant` замість `Actor` (T007, T024, T033, T039, plan: role hierarchy) (partial)

## Phase 11: Convergence

- [x] T076 Усунути дублювання базової ієрархії акторів у `src/com/eventrental/model/Actor.java` та `RentalParticipant.java`, залишивши узгоджений спільний предок `RentalParticipant` для ролей `Organizer`, `RentalManager` і `Installer` (plan: role hierarchy; T075) (partial)

## Phase 12: Convergence

- [x] T077 Виправити перевірку доступності в `src/com/eventrental/service/InMemoryAvailabilityService.java`: враховувати доступною лише одиницю зі станом `AVAILABLE` і виключити `RESERVED`, `IN_USE` та `DAMAGED` per FR-002/US1/AC2 (partial)
- [x] T078 Заборонити створення заявки без хоча б однієї валідної позиції та дублювання поза узгодженою кількістю типов; у `EquipmentSetService.formSet` перевірити фактичне призначення запитуваної кількості кожної позиції per FR-001/FR-004/FR-005/T023 (partial)
- [x] T079 Упорядкувати `docs/class-diagram.md` і послідовність UML із реальними сигнатурами Java-класів `EquipmentItem`, `RentalRequest` та `RequestPosition`, усунувши неіснуючі перевантаження per FR-017/T056 (partial)
- [x] T080 Розділити агрегатні перевірки в `tests/unit/EventRentalUnitTest.java` на окремі тестові класи для моделей, доступності, комплектування, станів і пошкоджень за T061–T067 (partial)

## Phase 13: Convergence

- [ ] T081 Уніфікувати сигнатури та залежності ролей у `docs/class-diagram.md` із реальними конструкторами Java-класів: `Organizer(String, String, RentalRequestService, AvailabilityService)` і `Installer(String, String, InstallationService, AvailabilityService)` per FR-017/SC-007/T056/T079 (partial)
