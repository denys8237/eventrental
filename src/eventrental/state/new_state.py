from __future__ import annotations

from eventrental.state.rental_request_state import RentalRequestState


class NewState(RentalRequestState):
    """Початковий стан заявки."""

    def can_form_equipment_set(self) -> bool: return True
    def can_start_installation(self) -> bool: return False
    def can_complete_installation(self) -> bool: return False
    def can_start_dismantling(self) -> bool: return False
    def can_report_damage(self) -> bool: return False
    def can_complete_return(self) -> bool: return False

    def form_equipment_set(self, request) -> None:
        raise NotImplementedError("Комплект потрібно сформувати через EquipmentSetService.")

    def start_installation(self, request) -> None:
        raise RuntimeError("Монтаж неможливий до формування комплекту.")

    def complete_installation(self, request) -> None:
        raise RuntimeError("Монтаж ще не розпочато.")

    def start_dismantling(self, request) -> None:
        raise RuntimeError("Демонтаж неможливий до монтажу.")

    def complete_return(self, request) -> None:
        raise RuntimeError("Повернення неможливе до демонтажу.")
