# Модель даних: збереження позицій заявки

Застосунок зберігає тільки позиції обраної композиції `RentalRequest *-- RequestPosition`. Інші частини демо-сценарію та in-memory репозиторії не переносяться до SQLite.

## Сутності предметної області

### Заявка прокату (`RentalRequest`)

- **Ідентифікатор**: `id` типу UUID; зовнішнє представлення для SQLite — текст.
- **Зв'язки**: композиційно містить список `RequestPosition`; має runtime `Event`.
- **Залежність**: інтерфейс `PositionStorageService` з пакета `com.eventrental.service`, переданий через `@Inject`-конструктор.
- **Правила**: заявка має валідний `Event`; позиції можна додавати лише у стані `NEW`; якщо запис позиції не вдався, список заявки не змінюється.
- **Створення**: через `RentalRequestFactory.create(Event)`, яка формує дочірній Injector; пряме `new RentalRequest(...)` у `src/main` не використовується.

### Позиція заявки (`RequestPosition`)

- **Обладнання**: об'єкт `Equipment`; `equipment_code` походить з його ідентифікатора, `equipment_name` — з його назви.
- **Кількість**: `requestedQuantity` з базового `RequestItem`; значення має бути додатним.
- **Статус доступності**: `availabilityStatus`; під час збереження в `addPosition` має початкове значення `UNAVAILABLE`.
- **Правила**: обладнання обов'язкове; кількість додатна; повторний тип обладнання для однієї заявки не додається.
- **Перехід**: створити та перевірити позицію → успішно зберегти → додати до колекції заявки.

### Рядок збереженої позиції (`RequestPositionRow`)

- **Пакет**: `com.eventrental.service`, поруч з абстракцією `PositionStorageService`; це нейтральний тип даних, а не SQLite-реалізація.
- **Дані**: представляє п'ять атрибутів рядка таблиці `request_positions`.

### Абстракції та реалізації

- `RentalRequestFactory` і `PositionStorageService` — інтерфейси у `com.eventrental.service`.
- `SQLitePositionStorageService` — реалізація `PositionStorageService` у `com.eventrental.persistence`; лише цей клас містить SQL.
- `EventRentalModule` і `GuiceRentalRequestFactory` — у відокремленому пакеті `com.eventrental.di`.
- Доменні класи та сервіси залежать лише від абстракцій `com.eventrental.service`, а не від `com.eventrental.persistence` чи Guice `Injector`.

## Реляційна схема

Таблиця `request_positions` містить рівно ці п'ять стовпців:

| Стовпець | SQLite тип | Джерело | Обмеження |
|---|---|---|---|
| `rental_request_id` | `TEXT` | `RentalRequest.id` | `NOT NULL`, UUID у канонічному текстовому представленні |
| `equipment_code` | `TEXT` | `RequestPosition.getEquipment().getId()` | `NOT NULL`, непорожній текст |
| `equipment_name` | `TEXT` | `RequestPosition.getEquipment().getName()` | `NOT NULL`, непорожній текст |
| `requested_quantity` | `INTEGER` | `RequestPosition.getRequestedQuantity()` | `NOT NULL`, більше нуля |
| `availability_status` | `TEXT` | `RequestPosition.getAvailabilityStatus()` | `NOT NULL`, одне з `AVAILABLE`, `PARTIALLY_AVAILABLE`, `UNAVAILABLE` |

**Ключ**: складений первинний ключ (`rental_request_id`, `equipment_code`) відповідає правилу однієї позиції на тип обладнання в межах заявки.

## Відповідальності сховища

- Інтерфейс `PositionStorageService` визначає операції збереження позиції, читання всіх позицій і підготовки нового набору.
- SQLite-реалізація містить увесь SQL, створює таблицю за відсутності, очищує всю таблицю `request_positions` на початку кожного запуску та виконує INSERT/SELECT.
- `EventRentalModule` прив'язує `PositionStorageService` до singleton-екземпляра SQLite-реалізації та через `@Provides` надає одне спільне singleton-з'єднання `Connection`.
- `RentalRequest` і HTML-генератор отримують той самий singleton-екземпляр `PositionStorageService` через Guice; `Main` закриває спільне з'єднання наприкінці роботи, включно з аварійним завершенням сценарію.
- Помилки JDBC явно передаються вгору; сервіс не підміняє невдалу операцію успішним результатом.
- Порядок читання для сторінки детермінований за `rental_request_id`, `equipment_code`.

## Статична вебсторінка

HTML-документ є похідним представленням, а не джерелом істини. Він будується лише з прочитаних зі сховища рядків і відображає всі п'ять стовпців. Значення клітинок екрануються саме як HTML-текстові вузли в порядку, що не допускає повторного екранування: `&` → `&amp;`, `<` → `&lt;`, `>` → `&gt;`, `"` → `&quot;`, `'` → `&#39;`. HTML-атрибути цим правилом не охоплюються. Документ записується в UTF-8 у `target/eventrental.html`.

## Життєвий цикл demo-даних

1. На початку кожного запуску створити таблицю, якщо її ще немає, та очистити всі рядки таблиці `request_positions`.
2. Під час `addPosition` спочатку успішно записати валідну позицію, потім додати її до заявки в пам'яті.
3. Після завершення сценаріїв прочитати збережені рядки та побудувати HTML.
4. Повторний запуск без `mvn clean` так само повністю очищує таблицю перед записом і залишає лише актуальний набір рядків.
5. Якщо читання SQLite повертає нуль рядків, HTML усе одно створюється: таблиця містить заголовки п'яти стовпців і не містить рядків даних.
