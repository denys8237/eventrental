# CRC-картки Python-реалізації

| Клас | Обов'язки | Співвиконавці |
|---|---|---|
| `RentalRequest` | Перевіряти R1-R7, узгоджувати колекцію та сховище | `Event`, `RequestPosition`, `RentalRequestResult`, `PositionStorageService` |
| `RequestPosition` | Переносити сирі значення і валідовану позицію | `AvailabilityStatus`, `RentalRequest` |
| `AvailabilityStatus` | Перелічувати допустимі стани доступності | `RequestPosition` |
| `RentalRequestResult` | Нести тип предметного результату та українське повідомлення | `RentalRequest`, `EventRentalWebView` |
| `PositionStorageService` | Оголошувати абстрактні операції читання і зміни | `SQLitePositionStorageService`, `RentalRequest` |
| `SQLitePositionStorageService` | Єдина реалізація SQL і тимчасової чи постійної SQLite-БД | `sqlite3`, `RequestPositionRow` |
| `EventRentalController` | Передавати розібрані значення моделі без предметної перевірки чи SQL | `RentalRequest`, `EventRentalWebView` |
| `EventRentalWebView` | Перетворювати предметні результати на HTTP-код і JSON | `RentalRequestResult` |
| `FastAPIEventRentalWebServer` | Реєструвати API-маршрути та статичну сторінку | `FastAPI`, `EventRentalController` |
