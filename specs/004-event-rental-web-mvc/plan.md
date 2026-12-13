# Implementation Plan: Вебінтерфейс MVC для позицій заявок EventRental

**Branch**: `mvc` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/004-event-rental-web-mvc/spec.md`

## Summary

Доповнити EventRental локальним вебінтерфейсом Javalin для перегляду, додавання, виправлення та видалення позицій заявки. Реалізація збереже розділення MVC: Javalin-адаптер розпізнає HTTP і JSON, контролер передає розпарені дані моделі, `RentalRequest` перевіряє R1-R7 і оновлює колекцію лише після успішної операції сховища, а вигляд перетворює типізований доменний результат на відповідь із кодом стану й даними.

## Technical Context

**Language/Version**: JDK 21

**Primary Dependencies**: Maven, Google Guice 7.0.0, Javalin 6.7.0, jackson-databind 2.23.1, slf4j-simple 2.0.20. Зафіксувати саме ці останні стабільні версії відповідних сумісних основних ліній; alpha-версію SLF4J 2.1 не використовувати.

**Storage**: SQLite JDBC у `target/eventrental.db`; схема `request_positions` не змінюється

**Testing**: JUnit і Surefire у проєкті не використовуються. Тестові сценарії запускає власний `com.eventrental.tests.EventRentalTestRunner` через Maven Exec Plugin з тестовим classpath: `mvn test-compile exec:java -Dexec.mainClass=com.eventrental.tests.EventRentalTestRunner -Dexec.classpathScope=test`. Перевірено за `pom.xml` і `src/test/java/com/eventrental/tests/EventRentalTestRunner.java`.

**Target Platform**: локальний вебсервер на порту 8080 для навчального сценарію

**Project Type**: єдиний Maven-застосунок із серверною Java-кодобазою та статичною вебсторінкою

**Performance Goals**: початкове завантаження та чотири CRUD-операції завершуються локально без накопичення затримок

**Constraints**: порт 8080, без зовнішнього сервера БД, без CSS-/JavaScript-бібліотек, лише власний `style.css`, дані змінюються через сторінку

**Scale/Scope**: одна заявка, таблиця позицій, чотири маршрути API та одна HTML-сторінка

## Constitution Check

*GATE: Має пройти перед Phase 0 і бути повторно перевіреним після Phase 1.*

- **PASS — архітектура MVC**: модель перевіряє предметні правила, контролер не перевіряє дані й не містить SQL, вигляд не змінює модель і перетворює доменні види на HTTP/JSON.
- **PASS — залежності**: конкретні класи вебсервера та сховища прив'язуються в `EventRentalModule`; доменні класи отримують тільки абстракції через Constructor Injection.
- **PASS — SQL**: усі SQL-запити залишаються в класах-сервісах сховища; SQLite-реалізація є єдиним місцем обробки таблиці.
- **PASS — технічний стек**: JDK 21, Maven, Guice 7, SQLite, Javalin 6, Jackson і slf4j-simple.
- **PASS — Singleton**: тільки `Connection`, вебсервер і чинний `PositionStorageService`; `RentalRequest` не Singleton.
- **PASS — видалення старого коду**: видаляються `cli`, `demo`, `StaticHtmlGenerator` та пов'язані з ними тестові точки.
- **PASS — документація**: оновлюються README і узгоджені UML/Mermaid/PlantUML-діаграми.

## Project Structure

### Documentation (this feature)

```text
specs/004-event-rental-web-mvc/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── api.md
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/com/eventrental/
│   │   ├── Main.java
│   │   ├── controller/EventRentalController.java
│   │   ├── di/EventRentalModule.java
│   │   ├── model/
│   │   │   └── RentalRequestResult.java
│   │   ├── persistence/SQLitePositionStorageService.java
│   │   ├── service/
│   │   ├── view/
│   │   │   ├── EventRentalWebResponse.java
│   │   │   └── EventRentalWebView.java
│   │   └── web/
│   │       ├── EventRentalWebServer.java
│   │       └── JavalinEventRentalWebServer.java
│   └── resources/public/
│       ├── index.html
│       ├── style.css
│       └── script.js
└── test/java/com/eventrental/
    ├── tests/contract/
    ├── tests/integration/
    └── tests/unit/
```

```text
docs/
├── class.mmd
├── sequence.mmd
└── component.puml
```

**Structure Decision**: однопроєктна Maven-структура. Вебзалежність ізольована в інтерфейсі `EventRentalWebServer` та Javalin-реалізації; контролер і вигляд не мають прямої залежності від типів Javalin. `EventRentalWebResponse` у пакеті `view` містить код стану й дані відповіді, але не типи Javalin або Jackson; вебсервер лише записує цей об'єкт у HTTP-відповідь.

## Complexity Tracking

Порушень конституції немає. Таблицю винятків заповнювати не потрібно.

## Рішення щодо реалізації

- **Версії залежностей**: зафіксувати `io.javalin:javalin:6.7.0`, `com.fasterxml.jackson.core:jackson-databind:2.23.1` і `org.slf4j:slf4j-simple:2.0.20`. Це останні стабільні версії відповідно у лінійках Javalin 6, Jackson 2 і SLF4J 2; SLF4J 2.1 наразі alpha і не використовується.
- **Відповідь MVC**: `EventRentalWebView` формує `EventRentalWebResponse` (код стану та JSON-сумісні дані) без API-типів Javalin/Jackson. `JavalinEventRentalWebServer` передає ці дані HTTP-відповіді, не визначаючи предметних результатів чи кодів самостійно.
- **Життєвий цикл SQLite**: `Main` не закриває з'єднання після запуску сервера. Обробник завершення програми (зокрема Ctrl+C) спершу зупиняє вебсервер, потім закриває єдине SQLite-з'єднання.
- **Конкурентний доступ**: усі звернення потоків вебсервера до заявки проходять через одну серіалізовану межу в моделі. Одна модельна операція охоплює перевірки й відповідний запис/оновлення, а також синхронізацію колекції; один singleton `Connection` спільний для сховища. Зокрема, перевірка R4 та вставлення виконуються як одна атомарна дія.
- **Наявні класи, що видаляються**: `com.eventrental.cli.ConsoleApplication`, `com.eventrental.cli.ConsoleInput`, `com.eventrental.demo.DemoApplication`, `com.eventrental.demo.DemoData`, `com.eventrental.web.StaticHtmlGenerator` і пов'язані з ними виклики.
- **Наявні класи, що змінюються**: `com.eventrental.Main` (вебзапуск і завершення), `com.eventrental.di.EventRentalModule` (зв'язування вебсервера та спільного сховища), `com.eventrental.model.RentalRequest` (читання, CRUD, перевірки й серіалізація операцій), `com.eventrental.model.RequestPosition` (створення з необроблених значень запиту), `com.eventrental.service.PositionStorageService` і `com.eventrental.persistence.SQLitePositionStorageService` (читання, вставлення, виправлення й видалення без очищення таблиці під час запуску). У `pom.xml` додаються зафіксовані залежності; наявний `exec-maven-plugin` запускає тестовий runner із параметрами `exec.mainClass` і `exec.classpathScope=test`. JUnit/Surefire не додаються.
- **Наявні тести, що видаляються**: `DemoDataTest`, `DemoRequestTest`, `HtmlGeneratorTest`, `HtmlGeneratorIntegrationTest`, `CliContractTest`, `DemoConsoleContractTest`.
- **Наявні тести, що змінюються**: `EventRentalTestRunner` (видаляє старі виклики й запускає нові сценарії), `RequestPositionTest`, `RentalRequestTest`, `RentalRequestStateTest`, `SQLitePositionStorageIntegrationTest`, `DocumentationContractTest`, `MainFailureContractTest`.
- **Нові класи**: `com.eventrental.controller.EventRentalController`, `com.eventrental.model.RentalRequestResult`, `com.eventrental.view.EventRentalWebView`, `com.eventrental.view.EventRentalWebResponse`, `com.eventrental.web.EventRentalWebServer`, `com.eventrental.web.JavalinEventRentalWebServer`.
- **Нові тести**: `EventRentalControllerTest` (передавання значень шляху/тіла та результати моделі), `EventRentalWebViewTest` (відображення результату у код стану й дані), `JavalinEventRentalWebServerIntegrationTest` (маршрути та HTTP/JSON), `RentalRequestConcurrencyTest` (атомарність перевірки R4 і запису). Вони додаються до `EventRentalTestRunner` і запускаються тим самим Maven-командним рядком із `classpathScope=test`.

## Post-Design Constitution Check

- **PASS**: модель, контролер, вигляд і Javalin-адаптер мають окремі відповідальності.
- **PASS**: доменні класи залежать від інтерфейсу сховища; конкретна прив'язка SQLite лишається в модулі Guice.
- **PASS**: усі SQL-запити плануються лише в `SQLitePositionStorageService`.
- **PASS**: статичні ресурси плануються у `src/main/resources/public`, а власний CSS без сторонніх бібліотек.
- **PASS**: README, три діаграмні артефакти та контракти залишаються узгодженими зі структурою.
