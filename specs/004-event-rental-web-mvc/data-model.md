# Модель даних

## RentalRequest

- `UUID id`: новий UUID для кожного запуску застосунку.
- `Event event`: початковий захід «Корпоративна конференція», дата сьогодні + 30 днів.
- `RentalRequestStatus status`: початкове значення `NEW`.
- `List<RequestPosition> positions`: синхронізована колекція поточного сховища.
- `PositionStorageService positionStorageService`: інтерфейс, не конкретна реалізація.

Колекція змінюється на додавання, виправлення або видалення лише після успішної SQL-операції. Усі рядки таблиці є логічними позиціями поточної заявки. Для PUT контролер передає моделі код зі шляху та необов'язковий код із тіла: відсутність коду в тілі дозволена, а модель порівнює наявний код із кодом шляху за R5. Невідповідність дає доменний результат `VALIDATION_FAILURE`, який вигляд відображає як HTTP 400.

## RequestPosition

- `equipmentCode`: рядок з `Equipment.id`, ідентифікатор у межах заявки.
- `equipmentName`: рядок з `Equipment.name`.
- `requestedQuantity`: ціле від 1 до 100.
- `availabilityStatus`: `AVAILABLE`, `PARTIALLY_AVAILABLE` або `UNAVAILABLE`.

Потрібно зберегти чинні перевіряючі конструктори й існуючий `addPosition`, але додати спосіб створення зі необроблених значень запиту без перевірки та винятків.

## PositionStorageService

- `prepareCurrentDataSet()`: тільки створити таблицю за потреби.
- `readPositions()`: прочитати всі рядки таблиці.
- `savePosition(request, position)`: вставити позицію.
- `updatePosition(equipmentCode, position)`: виправити рядок за кодом у всій таблиці.
- `deletePosition(equipmentCode)`: видалити рядок за кодом у всій таблиці.

`PositionStorageException` відокремлює відмову сховища від предметних відмов. SQL і перетворення результатів JDBC належать `SQLitePositionStorageService`.

## Доменний результат

- `SUCCESS`
- `VALIDATION_FAILURE`
- `NOT_FOUND`
- `STATE_CHANGE_FORBIDDEN`
- `STORAGE_FAILURE`

Кожен результат містить український текст пояснення й не містить HTTP-кодів чи знань Javalin/Jackson.

## Порядок перевірок

- POST: R6 → R1, R2, R3 → R4.
- DELETE: R6 → R7.
- PUT: R6 → R7 → R1, R2, R3, R5.
- R4 і R7 виконуються для всієї таблиці, а значення `rental_request_id` не береться до уваги.
- R4 застосовується до POST; PUT виправляє позицію з уже наявним ідентифікатором і не є дублікатом.
