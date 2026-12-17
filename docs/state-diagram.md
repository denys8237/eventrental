# UML: діаграма станів

```mermaid
---
title: Стани заявки та одиниць обладнання
---
stateDiagram-v2
    [*] --> NEW: створення RentalRequest

    NEW --> EQUIPMENT_SET_READY: успішний EquipmentSetService.form_set
    NEW --> NEW: відмова Installer.start_installation, OperationResult.failure

    EQUIPMENT_SET_READY --> INSTALLATION_IN_PROGRESS: Installer.start_installation
    INSTALLATION_IN_PROGRESS --> INSTALLATION_IN_PROGRESS: Installer.complete_installation
    INSTALLATION_IN_PROGRESS --> AWAITING_INSPECTION: Installer.start_dismantling після завершення монтажу
    AWAITING_INSPECTION --> AWAITING_INSPECTION: реєстрація пошкодження або перевірка справної одиниці
    AWAITING_INSPECTION --> COMPLETED: усі одиниці перевірені, EquipmentSetService.complete_return
    COMPLETED --> [*]

    note right of INSTALLATION_IN_PROGRESS
        Завершення монтажу лише встановлює внутрішній прапорець.
        До AWAITING_INSPECTION переходить демонтаж.
    end note

    state "Стани одиниці EquipmentItemStatus" as Item {
        [*] --> AVAILABLE
        AVAILABLE --> RESERVED: одиницю включено до комплекту
        RESERVED --> IN_USE: початок монтажу
        IN_USE --> DAMAGED: виявлено та зареєстровано пошкодження
        IN_USE --> AVAILABLE: повернення справної одиниці
    }
    note right of DAMAGED
        Пошкоджена одиниця лишається DAMAGED
        після перевірки й завершення повернення.
    end note
```
