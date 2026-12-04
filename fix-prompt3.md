Виконай задачу T076 з specs/001-event-rental-system/tasks.md (українською мовою):

1) Видали файл src/com/eventrental/model/Actor.java: він ніде не використовується, бо Organizer, RentalManager і Installer уже успадковують RentalParticipant.
2) У tasks.md у задачах T007, T024, T033, T039 заміни згадки `Actor` на `RentalParticipant` (файл T007 — src/com/eventrental/model/RentalParticipant.java). Перевір, щоб у plan.md, data-model.md і spec.md теж не лишилося `Actor` як назви базового класу.
3) Узгодь код із діаграмою класів docs/class.mmd: Organizer та Installer мають реалізовувати інтерфейс IEquipmentAvailability (`implements IEquipmentAvailability`) з методом checkAvailability(RentalRequest), як RentalManager.
4) Позначь T076 як виконану [x], скомпілюй проєкт і переконайся, що збірка проходить.

Після виконання видали цей файл fix-prompt3.md.
