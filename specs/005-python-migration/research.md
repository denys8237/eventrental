# Дослідження технічних рішень

## Мова й керування пакунками

- **Decision**: Python 3.14.10; uv 0.12.19; залежності фіксуються у `pyproject.toml` і блокуються локально `uv.lock`.
- **Rationale**: станом на 2026-12-15 Python 3.14.11 недоступна в локальному uv-джерелі, тому обрано найближчий доступний стабільний реліз 3.14.10. uv суміщує створення середовища, встановлення й запуск команд.
- **Alternatives considered**: Python 3.13 як довгостроково стабільна гілка та pip/venv.

## FastAPI та Uvicorn

- **Decision**: FastAPI 0.168.1 і Uvicorn 0.57.0.
- **Rationale**: FastAPI дає типізовані маршрути й перевірку HTTP-параметрів; Uvicorn є локальним ASGI-сервером на порту 8080.
- **Alternatives considered**: Flask/Django (не узгоджені конституцією), Javalin (лише Java-історія).

## Статичні файли вебсторінки

- **Decision**: зберігати `index.html`, `script.js` і `style.css` у `src/eventrental/static/`; FastAPI сервітиме їх за допомогою `StaticFiles(directory=..., html=True)` і підіймає `/` як каталогну сторінку.
- **Rationale**: це прийняте FastAPI-місце для статичних файлів у Python-пакеті й дозволяє перенести поточний Java-вміст без окремого шаблонізатора.
- **Alternatives considered**: окремий каталог `public/` поза пакетом (потребує складнішого визначення шляху) або HTML-шаблони Jinja (змінюють просту статичну сторінку без потреби).

## Тестування

- **Decision**: pytest 9.2.0; HTTP-тести запускають справжній `FastAPIEventRentalWebServer` на вільному порту й звертаються до нього стандартним `urllib`; тимчасові SQLite-файли або підставне сховище `FakePositionStorageService`.
- **Rationale**: так само перевіряла Java-версія (реальний Javalin на вільному порту), тож тест покриває й запуск/зупинку сервера; додаткова залежність HTTPX не потрібна; ізольовані БД запобігають впливу тестів на `data/eventrental.db`.
- **Alternatives considered**: HTTPX/`TestClient` (спершу обрано, відкинуто на ітерації 2: не перевіряє прив'язку порту й зупинку сервера), unittest (менш зручна параметризація).

## Dependency Injection

- **Decision**: явний композиційний корінь `di/EventRentalModule` (singleton-и з'єднання, сховища й вебсервера) і `di/ModuleRentalRequestFactory` замість Guice; dependency-injector не використано, бо граф із трьох singleton-ів простий.
- **Rationale**: конституція дозволяє бібліотеку лише для складного графа й забороняє приховане/статичне впровадження.
- **Alternatives considered**: явний wiring без бібліотеки (менше залежностей і зрозуміліше для цього проєкту), Guice (Java-інфраструктура).

## Перенесення Java-коду

- **Decision**: перемістити `src/` і `pom.xml` до `legacy-java/`; не змінювати їх після переміщення. Новий код створити у `src/eventrental/`.
- **Rationale**: це задовольняє вимогу читального архіву й однозначно відокремлює джерело поведінки від поточної реалізації.
- **Alternatives considered**: копіювання з дублікатами (ризик редагування двох кодових баз), залишення Java у корені (порушує вимогу перенесення).

## SQLite

- **Decision**: нова БД `data/eventrental.db`, таблиця та SQL у `SQLitePositionStorageService`; `prepare_current_data_set()` тільки виконує `CREATE TABLE IF NOT EXISTS`.
- **Rationale**: стандартний `sqlite3` задовольняє конституцію; нова БД не читає й не копіює `target/eventrental.db`; наявні рядки не очищаються.
- **Alternatives considered**: SQLAlchemy або зовнішній сервер БД (заборонені або непотрібні).
