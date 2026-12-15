# Контракт веб-API

Усі відповіді використовують UTF-8 і JSON. Відмовні змінні відповіді містять лише `message`.

## GET /api/EventRental

- Успіх `200`: `{"positions":[{"equipmentCode":"...","equipmentName":"...","requestedQuantity":1,"availabilityStatus":"AVAILABLE"}]}`
- Відмова сховища `500`: `{"message":"Не вдалося прочитати дані."}`

## POST /api/EventRental

Тіло:

```json
{"equipmentCode":"...","equipmentName":"...","requestedQuantity":1,"availabilityStatus":"AVAILABLE"}
```

- Успіх `201`: `{"message":"Позицію додано."}`
- Неправильний JSON або не об'єкт `400`: `{"message":"Некоректне JSON-тіло запиту."}`
- R1 порожній `equipmentCode` `400`: `{"message":"Поле equipmentCode є обов'язковим і має містити текст."}`
- R1 порожній `equipmentName` `400`: `{"message":"Поле equipmentName є обов'язковим і має містити текст."}`
- R2 `400`: `{"message":"Поле requestedQuantity має бути цілим числом від 1 до 100."}`
- R3 `400`: `{"message":"Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE."}`
- R4 `400`: `{"message":"Код обладнання <code> уже використано в заявці."}`
- Заявка не `NEW` `409`: `{"message":"Зміну позицій можна виконувати лише у стані NEW."}`
- Сховище `500`: `{"message":"Не вдалося змінити дані."}`

## PUT /api/EventRental/{equipmentCode}

Поле `equipmentCode` у тілі необов'язкове. Якщо поле передано й відрізняється від коду шляху, повертається предметна відмова.

- Успіх `200`: `{"message":"Позицію виправлено."}`
- R1 порожній `equipmentCode` `400`: `{"message":"Поле equipmentCode є обов'язковим і має містити текст."}`
- R1 порожній `equipmentName` `400`: `{"message":"Поле equipmentName є обов'язковим і має містити текст."}`
- R2 `400`: `{"message":"Поле requestedQuantity має бути цілим числом від 1 до 100."}`
- R3 `400`: `{"message":"Поле availabilityStatus має дорівнювати AVAILABLE, PARTIALLY_AVAILABLE або UNAVAILABLE."}`
- R5 `400`: `{"message":"Код обладнання <code> у тілі має відповідати коду <pathCode> у шляху."}`
- Відсутня позиція `404`: `{"message":"Позицію з кодом обладнання <equipmentCode> не знайдено."}`
- Заявка не `NEW` `409`: `{"message":"Зміну позицій можна виконувати лише у стані NEW."}`
- Неправильний JSON або не об'єкт `400`: `{"message":"Некоректне JSON-тіло запиту."}`
- Сховище `500`: `{"message":"Не вдалося змінити дані."}`

## DELETE /api/EventRental/{equipmentCode}

- Успіх `200`: `{"message":"Позицію видалено."}`
- Відсутня позиція `404`: `{"message":"Позицію з кодом обладнання <equipmentCode> не знайдено."}`
- Заявка не `NEW` `409`: `{"message":"Зміну позицій можна виконувати лише у стані NEW."}`
- Сховище `500`: `{"message":"Не вдалося змінити дані."}`

## Інші відповіді вигляду

- Неочікувана помилка сервера `500`: `{"message":"Сталася неочікувана помилка сервера."}`
- Успішний рядок запуску: `Вебсервер запущено: http://localhost:8080/`
- Зайнятий порт: повний рядок виводу `ВІДМОВА: Порт 8080 зайнятий.` із кодом завершення `1`

## Статична сторінка

`GET /` повертає переносну копію Java-статичних файлів з FastAPI `StaticFiles`. Сторінка надсилає запити лише до чотирьох маршрутів вище.
