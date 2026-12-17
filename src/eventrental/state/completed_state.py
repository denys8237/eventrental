from __future__ import annotations

from eventrental.state.rental_request_state import RentalRequestState


class CompletedState(RentalRequestState):
    """Кінцевий стан заявки."""

    def can_form_equipment_set(self) -> bool: return False
    def can_start_installation(self) -> bool: return False
    def can_complete_installation(self) -> bool: return False
    def can_start_dismantling(self) -> bool: return False
    def can_report_damage(self) -> bool: return False
    def can_complete_return(self) -> bool: return False

    def form_equipment_set(self, request) -> None:
        raise RuntimeError("Заявка вже завершена.")

    def start_installation(self, request) -> None:
        raise RuntimeError("Заявка вже завершена.")

    def complete_installation(self, request) -> None:
        raise RuntimeError("Заявка вже завершена.")

    def start_dismantling(self, request) -> None:
        raise RuntimeError("Заявка вже завершена.")

    def complete_return(self, request) -> None:
        raise RuntimeError("Заявка вже завершена.")
