# Модель даних

## RentalRequest

- Ідентифікатор: Python `UUID`.
- Подія: `Event` із назвою «Корпоративна конференція», дата сьогодні + 30 днів.
- Стан: початково `NEW`.
- Позиції: колекція `RequestPosition`, узгоджена зі сховищем.
- Сховище: абстракція `PositionStorageService`.

Колекція змінюється тільки після успішної SQL-операції. Усі рядки таблиці належать поточній логічній заявці незалежно від технічного `rental_request_id`.

## RequestPosition

- `equipment_code: str`
- `equipment_name: str`
- `requested_quantity: int`
- `availability_status: AvailabilityStatus`

Клас зберігає перевіряючий конструктор і окремий безпомилковий спосіб створення зі сирих значень запиту для контролера.

## AvailabilityStatus

Допустимі значення: `AVAILABLE`, `PARTIALLY_AVAILABLE`, `UNAVAILABLE`.

## PositionStorageService

Python `ABC` (`service/position_storage_service.py`) оголошує:

- `prepare_current_data_set()`
- `read_positions()`
- `save_position(request, position)`
- `update_position(equipment_code, position)`
- `delete_position(equipment_code)`

## SQLitePositionStorageService

Єдина реалізація SQL. Читає й змінює таблицю `request_positions` через стандартний `sqlite3`.

Схема:

```text
rental_request_id TEXT NOT NULL
equipment_code TEXT NOT NULL
equipment_name TEXT NOT NULL
requested_quantity INTEGER NOT NULL
availability_status TEXT NOT NULL
PRIMARY KEY (rental_request_id, equipment_code)
```

## Доменний результат

`RentalRequestResult` містить вид результату й український текст, але не HTTP-коди:

- `SUCCESS`
- `VALIDATION_FAILURE`
- `NOT_FOUND`
- `STATE_CHANGE_FORBIDDEN`
- `STORAGE_FAILURE`

## Порядок перевірок

- POST: R6 → R1, R2, R3 → R4.
- DELETE: R6 → R7.
- PUT: R6 → R7 → R1, R2, R3, R5.
- R4 перевіряє всі рядки таблиці незалежно від `rental_request_id`.
- PUT змінює наявну позицію й не створює дублікат.
