# UML: діаграма прецедентів

```plantuml
@startuml
left to right direction
skinparam actorStyle awesome
skinparam packageStyle rectangle

title Варіанти використання EventRental

actor "Організатор" as Organizer
actor "Менеджер прокату" as Manager
actor "Монтажник" as Installer

rectangle "Система EventRental" {
  usecase "Створити заявку" as UC1
  usecase "Додати позиції заявки" as UC2
  usecase "Перевірити доступність" as UC3
  usecase "Сформувати комплект обладнання" as UC4
  usecase "Розпочати монтаж" as UC5
  usecase "Завершити монтаж" as UC6
  usecase "Виконати демонтаж" as UC7
  usecase "Зафіксувати пошкодження одиниці\nз описом" as UC8
  usecase "Перевірити одиницю комплекту" as UC9
  usecase "Завершити повернення" as UC10
  usecase "Відхилити монтаж до комплектування" as UC11
}

Organizer --> UC1
Organizer --> UC2
Manager --> UC3
Manager --> UC4
Manager --> UC8
Manager --> UC9
Manager --> UC10
Installer --> UC5
Installer --> UC6
Installer --> UC7
Installer --> UC11

UC1 ..> UC2 : <<include>>
UC4 ..> UC3 : <<include>>
UC10 ..> UC9 : <<include>>
UC8 ..> UC9 : <<extend>> [пошкодження виявлено]
note bottom of UC1
  Organizer.createRequest(Event)
  Organizer.addPosition(RentalRequest, String, int)
end note
note bottom of UC4
  RentalManager.checkAvailability(RentalRequest)
  RentalManager.formEquipmentSet(RentalRequest)
  EquipmentSetService.formSet(RentalRequest)
end note
note bottom of UC7
  Installer.startDismantling(RentalRequest)
  Цей виклик переводить заявку в AWAITING_INSPECTION.
end note
note bottom of UC8
  RentalManager.reportDamage(RentalRequest, String, String)
end note
note bottom of UC10
  RentalManager.completeReturn(RentalRequest)
end note
note right of UC11
  Контрольна заявка лишається NEW.
  Основний цикл: NEW -> EQUIPMENT_SET_READY
  -> INSTALLATION_IN_PROGRESS
  -> AWAITING_INSPECTION -> COMPLETED.
  Саме демонтаж веде до AWAITING_INSPECTION.
end note
@enduml
```
