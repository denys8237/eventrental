from __future__ import annotations

from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.state.rental_request_state import RentalRequestState


class EquipmentSetReadyState(RentalRequestState):
    """Заявка має готовий комплект і очікує монтажу."""

    def can_form_equipment_set(self) -> bool: return False
    def can_start_installation(self) -> bool: return True
    def can_complete_installation(self) -> bool: return False
    def can_start_dismantling(self) -> bool: return False
    def can_report_damage(self) -> bool: return False
    def can_complete_return(self) -> bool: return False

    def form_equipment_set(self, request) -> None:
        raise RuntimeError("Комплект уже сформовано.")

    def start_installation(self, request) -> None:
        from eventrental.state.installation_state import InstallationState
        request.status = RentalRequestStatus.INSTALLATION_IN_PROGRESS
        request.state = InstallationState()

    def complete_installation(self, request) -> None:
        raise RuntimeError("Спочатку потрібно почати монтаж.")

    def start_dismantling(self, request) -> None:
        raise RuntimeError("Спочатку потрібно виконати монтаж.")

    def complete_return(self, request) -> None:
        raise RuntimeError("Повернення неможливе до демонтажу.")
