from __future__ import annotations

from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.rental_request_state import RentalRequestState


class AwaitingInspectionState(RentalRequestState):
    """Стан очікування перевірки повернутого обладнання."""

    def can_form_equipment_set(self) -> bool: return False
    def can_start_installation(self) -> bool: return False
    def can_complete_installation(self) -> bool: return False
    def can_start_dismantling(self) -> bool: return False
    def can_report_damage(self) -> bool: return True
    def can_complete_return(self) -> bool: return True

    def form_equipment_set(self, request) -> None:
        raise RuntimeError("Комплект уже сформовано.")

    def start_installation(self, request) -> None:
        raise RuntimeError("Монтаж уже завершено.")

    def complete_installation(self, request) -> None:
        raise RuntimeError("Монтаж уже завершено.")

    def start_dismantling(self, request) -> None:
        raise RuntimeError("Демонтаж уже виконано.")

    def complete_return(self, request) -> None:
        from eventrental.state.completed_state import CompletedState
        request.status = RentalRequestStatus.COMPLETED
        request.state = CompletedState()
