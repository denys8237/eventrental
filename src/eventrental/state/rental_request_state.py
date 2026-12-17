from __future__ import annotations

from abc import ABC, abstractmethod


class RentalRequestState(ABC):
    """Контракт допустимих операцій у поточному стані заявки."""

    @abstractmethod
    def can_form_equipment_set(self) -> bool: ...

    @abstractmethod
    def can_start_installation(self) -> bool: ...

    @abstractmethod
    def can_complete_installation(self) -> bool: ...

    @abstractmethod
    def can_start_dismantling(self) -> bool: ...

    @abstractmethod
    def can_report_damage(self) -> bool: ...

    @abstractmethod
    def can_complete_return(self) -> bool: ...

    @abstractmethod
    def form_equipment_set(self, request) -> None: ...

    @abstractmethod
    def start_installation(self, request) -> None: ...

    @abstractmethod
    def complete_installation(self, request) -> None: ...

    @abstractmethod
    def start_dismantling(self, request) -> None: ...

    @abstractmethod
    def complete_return(self, request) -> None: ...
