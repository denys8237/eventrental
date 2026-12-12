# Швидкий запуск і перевірка

## Передумови

- JDK 21 або новіший (наявний JDK 26 підходить для перевірки), а `JAVA_HOME` має вказувати на нього.
- Maven 3.9.9 поза репозиторієм, з каталогом `bin` у користувацькому `PATH`.
- Мережевий доступ потрібен Maven лише для першого завантаження залежностей.

Перевірити версії:

```powershell
java -version
mvn -version
```

## Збірка та демонстраційний запуск

З кореня репозиторію:

```powershell
mvn clean compile exec:java
```

Очікувано: зберігаються всі наявні сценарії та українські повідомлення; наприкінці друкуються окремі рядки:

```text
УСПІХ: Дані збережено у target/eventrental.db
УСПІХ: Вебсторінку створено: target/eventrental.html
```

Після запуску мають існувати `target/eventrental.db` і `target/eventrental.html`. Відкрийте HTML у браузері без локального сервера.

## Перевірка тестів

Запустити перенесений наявний тестовий runner:

```powershell
mvn test-compile exec:java -Dexec.mainClass=com.eventrental.tests.EventRentalTestRunner -Dexec.classpathScope=test
```

Очікуваний результат — повідомлення тестового runner про успішне завершення всіх сценаріїв і нульовий код завершення процесу.

## Перевірка SQLite та повторного запуску

За наявності Python 3 використати стандартний модуль `sqlite3`:

```powershell
python -c "import sqlite3; c=sqlite3.connect('target/eventrental.db'); print(c.execute('PRAGMA table_info(request_positions)').fetchall()); print(c.execute('SELECT rental_request_id,equipment_code,equipment_name,requested_quantity,availability_status FROM request_positions').fetchall())"
```

Очікується рівно п'ять визначених стовпців і демо-позиція з `equipment_code=LIGHT`, кількістю `2` та статусом `UNAVAILABLE`. Ідентифікатор заявки є випадковим UUID, назва обладнання береться з demo-даних.

Повторити `mvn compile exec:java` без `mvn clean`, а потім знову виконати запит. Кількість рядків має дорівнювати поточній кількості demo-позицій, а не сумі з попередніх запусків.

## Перевірка HTML та регресії

- Переконатися, що `target/eventrental.html` читається як UTF-8 і показує значення, прочитані з SQLite.
- Перевірити, що спеціальні HTML-символи в кожній клітинці екрановані.
- Порівняти наявні рядки й порядок консольного виводу з базовим контрактом; дозволені лише випадковий UUID та два специфіковані фінальні повідомлення.
- У unit-тесті підмінити інтерфейс сховища реалізацією, що кидає помилку запису; підтвердити українську відмову та відсутність позиції у списку заявки.
