# Implementation Plan: Перенесення EventRental з Java на Python

**Branch**: `individual` | **Date**: 2026-12-15 | **Spec**: [spec.md](./spec.md)

## Summary

Перенести останню Java-реалізацію вебзастосунку EventRental у Python-проєкт із FastAPI, Uvicorn, `sqlite3` і `pytest`, зберігаючи Java-поведінку, JSON-маршрути, правила R1-R7 і MVC-структуру. Поточні Java-файли й Maven-конфігурацію буде фізично переміщено до `legacy-java`; у корені залишиться Python-джерело, статичний вебінтерфейс і документація нової реалізації.

## Technical Context

**Language/Version**: Python 3.14.10 (3.14.11 недоступна в поточному uv-джерелі)

**Primary Dependencies**: uv 0.12.19, FastAPI 0.168.1, Uvicorn 0.57.0, dependency-injector 4.49.1 лише за потреби складного графа, HTTPX 0.29.0 для тестування ASGI, pytest 9.2.0

**Storage**: локальний SQLite-файл `data/eventrental.db`, стандартний модуль `sqlite3`

**Testing**: `pytest` для unit-, integration- і contract-тестів

**Target Platform**: локальний навчальний застосунок на Windows/Linux/macOS

**Project Type**: модульний вебзастосунок із FastAPI-маршрутами та серверним статичним HTML/CSS/JavaScript

**Performance Goals**: локальний навчальний застосунок обслуговує малий набір позицій

**Constraints**: порт 8080, без зовнішньої БД, зміни даних лише через вебінтерфейс, SQL лише у класі-сервісі сховища

**Scale/Scope**: одна заявка, таблиця `request_positions`, три предметні ролі й чотири HTTP-маршрути

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Python і інструменти**: використати uv і зафіксовані версії у `pyproject.toml`; не допускати Maven/Guice/Javalin/JDBC у новому коді.
- **Класова відповідальність**: кожен модуль має єдину роль; доменні класи залежать від `Protocol`/`ABC`, конкретні реалізації прив'язуються в композиційному корені.
- **MVC**: модель перевіряє предметні правила й не повертає HTTP-коди; контролер не містить SQL і предметних перевірок; вигляд перетворює доменні результати.
- **SQLite**: SQL тільки у `SQLitePositionStorageService`; тестова БД тимчасова або підставне сховище.
- **Вебсервер**: FastAPI + Uvicorn, порт 8080, статичні файли з `src/eventrental/static/`, маршрути як у задачі 004.
- **Документація**: оновити UML і CRC у `docs/`; архівні Java-файли не редагувати.
- **Мова**: назви предметних класів англійською, методи й атрибути Python-конвенції, помилки й повідомлення українською.

## Project Structure

### Documentation (this feature)

```text
specs/005-python-migration/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── api.md
└── tasks.md
```

### Source Code (repository root)

```text
legacy-java/
├── src/
└── pom.xml

src/
└── eventrental/
    ├── __init__.py
    ├── __main__.py
    ├── main.py
    ├── model/
    │   ├── availability_status.py
    │   ├── equipment.py
    │   ├── request_position.py
    │   ├── rental_request.py
    │   └── rental_request_result.py
    ├── service/
    │   ├── interfaces.py
    │   ├── position_storage.py
    │   └── sqlite_position_storage.py
    ├── controller/
    │   └── event_rental_controller.py
    ├── view/
    │   └── event_rental_web_view.py
    ├── web/
    │   ├── fastapi_event_rental_web_server.py
    │   └── web_server.py
    └── static/
        ├── index.html
        ├── script.js
        └── style.css

tests/
├── unit/
├── integration/
└── contract/

data/
└── eventrental.db

pyproject.toml
README.md
```

**Structure Decision**: обрано єдиний пакетний Python-проєкт із доменом, сервісом сховища, MVC та FastAPI-адаптером. Це найменша структура, яка зберігає інверсію залежностей і дозволяє підставляти сховище у unit-/contract-тестах.

## Complexity Tracking

> Заповнюється лише за наявності обґрунтованого порушення gate.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Немає порушень | Конституційні вимоги виконуються запропонованою структурою та стеком | Інші варіанти не потрібні |

## Post-Design Constitution Re-check

- Збережено Java-файли лише як джерело в `legacy-java`; новий код не редагує архів.
- Обрано uv, FastAPI, Uvicorn, `sqlite3` і `pytest`; dependency-injector може не використовуватися для простого графа.
- Статичні файли розміщуються у прийнятому для FastAPI пакеті `src/eventrental/static/`.
- У моделі немає HTTP-кодів; SQL обмежено класом-сервісом сховища; MVC і документи залишаються узгодженими.
- Тестові SQLite-файли та підставні сховища ізолюють тестові сценарії від постійної БД.
