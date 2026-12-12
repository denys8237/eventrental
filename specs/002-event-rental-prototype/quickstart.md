# Quickstart: перевірка імітаційного прототипу

## Передумови

- Встановлено Java 17 або новішу версію.
- Термінал відкрито в корені репозиторію.
- Джерела знаходяться в `src/com/eventrental/`.

## Компіляція

PowerShell (Windows):

```powershell
chcp 65001
javac -encoding UTF-8 -d out src/com/eventrental/*.java src/com/eventrental/cli/*.java src/com/eventrental/demo/*.java src/com/eventrental/model/*.java src/com/eventrental/repository/*.java src/com/eventrental/role/*.java src/com/eventrental/service/*.java src/com/eventrental/state/*.java tests/*.java tests/unit/*.java tests/integration/*.java tests/contract/*.java
```

Linux/macOS:

```bash
javac -encoding UTF-8 -d out src/com/eventrental/*.java src/com/eventrental/cli/*.java src/com/eventrental/demo/*.java src/com/eventrental/model/*.java src/com/eventrental/repository/*.java src/com/eventrental/role/*.java src/com/eventrental/service/*.java src/com/eventrental/state/*.java tests/*.java tests/unit/*.java tests/integration/*.java tests/contract/*.java
```

## Запуск demo

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out com.eventrental.Main
```

Прототип не очікує вводу. Очікуваний ланцюжок:

```text
NEW
EQUIPMENT_SET_READY
INSTALLATION_IN_PROGRESS
AWAITING_INSPECTION
COMPLETED
```

Також у виводі має бути чітка відмова монтажу до формування комплекту зі збереженням статусу `NEW`.

## Запуск усіх тестів

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out com.eventrental.tests.EventRentalTestRunner
```

Очікуваний завершальний рядок:

```text
Усі тестові сценарії пройдені успішно.
```

## Мінімальна перевірка вимог

1. Переконайтеся, що каталог містить лише три demo-одиниці.
2. Переконайтеся, що комплект містить рівно `LIGHT-001` і `LIGHT-002`.
3. Переконайтеся, що `LIGHT-003` не входить до комплекту й доступна.
4. Переконайтеся, що спроба монтажу до комплектування відхилена і статус залишився `NEW`.
5. Переконайтеся, що пошкодження прив'язане до `LIGHT-002`.
6. Переконайтеся, що опис точно дорівнює «Подряпина корпусу».
7. Переконайтеся, що всі одиниці комплекту перевірені перед `COMPLETED`.

Деталі контракту описані в [contracts/demo-console.md](./contracts/demo-console.md); сутності — у [data-model.md](./data-model.md).
