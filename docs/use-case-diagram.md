# UML: діаграма прецедентів Use Case

```mermaid
flowchart LR
    Organizer((Organizer))
    RentalManager((RentalManager))
    Installer((Installer))
    Warehouse((Сервіс складського обліку))

    UC1[Створити заявку]
    UC2[Додати позиції заявки]
    UC3[Перевірити доступність]
    UC4[Сформувати комплект]
    UC5[Виконати монтаж]
    UC6[Виконати демонтаж]
    UC7[Зареєструвати пошкодження]
    UC8[Підтвердити повернення]

    Organizer --> UC1
    Organizer --> UC2
    RentalManager --> UC3
    RentalManager --> UC4
    Installer --> UC5
    Installer --> UC6
    RentalManager --> UC7
    RentalManager --> UC8

    UC4 -. <<include>> .-> UC3
    UC8 -. <<include>> .-> UC7
    Warehouse --> UC3
    Warehouse --> UC4
```
