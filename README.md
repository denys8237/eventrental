# EventRental

Навчальний консольний застосунок моделює прокат обладнання для подій: створення заявки, перевірку наявності,
комплектування, монтаж і повернення. Для демонстрації в SQLite зберігаються позиції заявки: UUID заявки,
код і назва обладнання, запитана кількість та статус доступності. Решта каталогу й процесу лишається in-memory.

Guice збирає singleton SQLite-сховище та спільне JDBC-з'єднання в `EventRentalModule`. Створена в `Main`
фабрика передає runtime-подію через дочірній Injector і отримує `RentalRequest` з обов'язково впровадженим
`PositionStorageService`.

Потрібні JDK 21 або новіший і Maven. Артефакт Maven має назву `eventrental`.

## Windows (PowerShell)

```powershell
chcp 65001
$env:JAVA_HOME="C:\Шлях\До\JDK"
mvn clean compile exec:java
```

## Перевірка тестів

```powershell
mvn test-compile exec:java "-Dexec.mainClass=com.eventrental.tests.EventRentalTestRunner" "-Dexec.classpathScope=test"
```

## Артефакти

- `target/eventrental.db` — локальна SQLite-база з таблицею `request_positions` (п'ять полів позиції).
- `target/eventrental.html` — статична UTF-8 сторінка з даними з бази.
