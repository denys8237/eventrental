from __future__ import annotations

from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.rental_request_state import RentalRequestState


class InstallationState(RentalRequestState):
    """Стан монтажу та демонтажу обладнання."""

    def __init__(self):
        self._installation_completed = False

    def can_form_equipment_set(self) -> bool: return False
    def can_start_installation(self) -> bool: return False
    def can_complete_installation(self) -> bool: return not self._installation_completed
    def can_start_dismantling(self) -> bool: return self._installation_completed
    def can_report_damage(self) -> bool: return False
    def can_complete_return(self) -> bool: return False

    def form_equipment_set(self, request) -> None:
        raise RuntimeError("Комплект уже сформовано.")

    def start_installation(self, request) -> None:
        raise RuntimeError("Монтаж уже розпочато.")

    def complete_installation(self, request) -> None:
        self._installation_completed = True

    def start_dismantling(self, request) -> None:
        if not self._installation_completed:
            raise RuntimeError("Спочатку потрібно завершити монтаж.")
        from eventrental.state.awaiting_inspection_state import AwaitingInspectionState
        request.status = RentalRequestStatus.AWAITING_INSPECTION
        request.state = AwaitingInspectionState()

    def complete_return(self, request) -> None:
        raise RuntimeError("Спочатку потрібно провести демонтаж.")
