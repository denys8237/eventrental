# Модель даних: імітаційний прототип

## RentalRequest

Представляє одну demo-заявку на майбутній захід.

- `id`: UUID
- `event`: майбутній `Event`
- `positions`: список `RequestPosition`
- `equipmentSet`: опціональний `EquipmentSet`
- `status`: поточний стан заявки
- `damageReports`: список звітів пошкодження

Правила:

- Demo-заявка одна і створюється під час запуску.
- Позиція для типу `LIGHT` має кількість `2`.
- Статус змінюється лише допустимими операціями State-патерну.

## RequestPosition

Представляє запит типу обладнання.

- `equipmentId`: `LIGHT`
- `quantity`: `2`

Правило: demo-лінія не може містити інші типи або кількість, відмінну від `2`.

## Equipment

Тип обладнання в каталозі.

- `id`: `LIGHT`
- `name`: світлове обладнання
- `category`: світло
- `items`: три одиниці

## EquipmentItem

Конкретна одиниця одного типу.

- `id`: унікальний рядковий ідентифікатор
- `status`: доступний або пошкоджений

Demo-одиниці:

- `LIGHT-001`: у комплекті, справна
- `LIGHT-002`: у комплекті, пошкоджена з описом «Подряпина корпусу»
- `LIGHT-003`: поза комплектом, доступна

## EquipmentSet

Конкретний комплект для заявки.

- `items`: `LIGHT-001`, `LIGHT-002`

Правила:

- Містить точно дві одиниці.
- Не може використовувати `LIGHT-003`.
- Усі одиниці комплекту мають бути перевірені перед завершенням повернення.

## DamageReport

Зв'язок пошкодження із заявкою й одиницею.

- `rentalRequestId`: ID demo-заявки
- `equipmentItemId`: `LIGHT-002`
- `description`: `Подряпина корпусу`

Правило: пошкодження не може посилатися на одиницю поза комплектом заявки.

## Стани RentalRequest

- `NEW`
- `EQUIPMENT_SET_READY`
- `INSTALLATION_IN_PROGRESS`
- `AWAITING_INSPECTION`
- `COMPLETED`

Допустимі переходи:

```text
NEW -> EQUIPMENT_SET_READY
EQUIPMENT_SET_READY -> INSTALLATION_IN_PROGRESS
INSTALLATION_IN_PROGRESS -> AWAITING_INSPECTION
AWAITING_INSPECTION -> COMPLETED
```

Недопустимий сценарій:

```text
NEW -> attempt START_INSTALLATION -> NEW
```
