# CRC-картки ключових класів

## RentalRequest

| Responsabilites | Collaborators |
|---|---|
| Зберігати основні дані заявки; додавати позиції; змінювати комплект і стан | `Event`, `RequestPosition`, `EquipmentSet`, `RentalRequestState`, `DamageReport` |

## RequestPosition

| Responsabilites | Collaborators |
|---|---|
| Зберігати тип обладнання та потрібну кількість; зберігати статус доступності | `Equipment`, `AvailabilityStatus` |

## EquipmentSet

| Responsabilites | Collaborators |
|---|---|
| Зберігати конкретні одиниці комплекту; фіксувати перевірку одиниць | `RentalRequest`, `EquipmentItem` |

## Organizer

| Responsabilites | Collaborators |
|---|---|
| Створювати заявку і додавати позиції від імені Організатора | `RentalParticipant`, `RentalRequestService`, `Event` |

## RentalManager

| Responsabilites | Collaborators |
|---|---|
| Перевіряти доступність, формувати комплект, фіксувати пошкодження та повернення | `AvailabilityService`, `EquipmentSetService`, `DamageService` |

## Installer

| Responsabilites | Collaborators |
|---|---|
| Починати монтаж, завершувати монтаж і демонтаж | `RentalParticipant`, `InstallationService`, `RentalRequest` |

## RentalRequestRepository / EquipmentRepository

| Responsabilites | Collaborators |
|---|---|
| Надавати абстрактний доступ до заявок і каталогу обладнання | `InMemoryRentalRepository`, моделі предметної області |

## AvailabilityService

| Responsabilites | Collaborators |
|---|---|
| Перевіряти кількість доступних одиниць для заявленої дати | `RentalRequest`, `RequestPosition`, `EquipmentItem`, `RentalRequestRepository` |

## EquipmentSetService

| Responsabilites | Collaborators |
|---|---|
| Формувати комплект і підтверджувати повернення | `RentalRequest`, `EquipmentSet`, `AvailabilityService`, `EquipmentRepository` |

## InstallationService

| Responsabilites | Collaborators |
|---|---|
| Контролювати допустимі переходи монтажу й демонтажу | `RentalRequest`, `RentalRequestState`, `EquipmentItem` |

## DamageService

| Responsabilites | Collaborators |
|---|---|
| Перевіряти належність одиниці комплекту і створювати звіт про пошкодження | `RentalRequest`, `EquipmentSet`, `EquipmentItem`, `DamageReport` |
