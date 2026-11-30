# Модель даних: EventRental

## RentalRequest

**Призначення**: заявка Організатора на оренду.

**Поля**:
- `id: UUID` — унікальний ідентифікатор заявки.
- `eventDate: LocalDate` — дата заходу.
- `event: Event` — місце проведення заходу.
- `positions: List<RequestPosition>` — запитувані позиції.
- `equipmentSet: EquipmentSet` — сформований комплект або `null`.
- `status: RentalRequestStatus` — поточний стан заявки.
- `state: RentalRequestState` — об'єкт, що контролює допустимі переходи.

**Валідація**:
- Дата не може бути минулою.
- Список позицій не може бути порожнім.
- Перехід у наступний стан допускається лише поточним об'єктом стану.

**Зв'язки**:
- Має нуль або більше `RequestPosition`.
- Має нуль або один `EquipmentSet`.
- Має нуль або більше `DamageReport`.

## RequestPosition

**Поля**:
- `equipment: Equipment` — запитувана позиція каталогу.
- `requestedQuantity: int` — потрібна кількість.
- `availabilityStatus: AvailabilityStatus` — доступна, частково доступна або недоступна.

**Валідація**:
- Кількість має бути більшою за нуль.
- Тип обладнання має існувати в каталозі.

## Equipment

**Поля**:
- `id: String`
- `name: String`
- `category: String`
- `items: List<EquipmentItem>`

**Валідація**:
- Назва та ідентифікатор не можуть бути порожніми.

## EquipmentItem

**Поля**:
- `itemId: String`
- `status: EquipmentItemStatus`
- `damageReport: DamageReport` — необов'язковий зв'язок.

**Допустимі стани**:
- `AVAILABLE`
- `RESERVED`
- `IN_USE`
- `DAMAGED`

**Валідація**:
- Одна одиниця не може одночасно належати двом сформованим комплектам на ту саму дату.
- Пошкоджена одиниця не може бути зарезервована.

## EquipmentSet

**Поля**:
- `id: UUID`
- `request: RentalRequest`
- `items: List<EquipmentItem>`
- `inspectionCompleted: boolean`

**Валідація**:
- Не може містити одиницю, що належить іншій заявці на перекриваючу дату.
- Повернення завершується лише після перевірки всіх одиниць.

## Event

**Поля**:
- `name: String`
- `location: String`
- `eventDate: LocalDate`

**Валідація**:
- Назва, локація й дата обов'язкові.

## DamageReport

**Поля**:
- `id: UUID`
- `request: RentalRequest`
- `item: EquipmentItem`
- `description: String`
- `reportedAt: LocalDateTime`

**Валідація**:
- Опис не може бути порожнім.
- Пошкодження реєструється для одиниці зі сформованого комплекту заявки.

## Клас стану заявки

**RentalRequestStatus**:
- `NEW`
- `EQUIPMENT_SET_READY`
- `INSTALLATION_IN_PROGRESS`
- `AWAITING_INSPECTION`
- `COMPLETED`

**Дозволені переходи**:
- `NEW → EQUIPMENT_SET_READY`
- `EQUIPMENT_SET_READY → INSTALLATION_IN_PROGRESS`
- `INSTALLATION_IN_PROGRESS → AWAITING_INSPECTION`
- `AWAITING_INSPECTION → COMPLETED`
