# UML: діаграма станів

## Стан заявки

```mermaid
---
title: Життєвий цикл заявки
---
stateDiagram-v2
    [*] --> NEW
    NEW --> EQUIPMENT_SET_READY: успішне формування комплекту
    EQUIPMENT_SET_READY --> INSTALLATION_IN_PROGRESS: початок монтажу
    INSTALLATION_IN_PROGRESS --> AWAITING_INSPECTION: монтаж завершено
    INSTALLATION_IN_PROGRESS --> AWAITING_INSPECTION: демонтаж виконано
    AWAITING_INSPECTION --> COMPLETED: усі одиниці перевірені
    COMPLETED --> [*]

    NEW --> NEW: недопустима операція
    EQUIPMENT_SET_READY --> EQUIPMENT_SET_READY: недопустима операція
```

## Стан конкретної одиниці

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE
    AVAILABLE --> RESERVED: одиницю включено до комплекту
    RESERVED --> IN_USE: монтаж розпочато
    IN_USE --> AVAILABLE: повернення підтверджено
    IN_USE --> DAMAGED: пошкодження зафіксовано
    RESERVED --> DAMAGED: пошкодження виявлено після повернення
    DAMAGED --> [*]
```
