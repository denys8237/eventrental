from __future__ import annotations

from eventrental.model.rental_request import RentalRequest
from eventrental.service.rental_request_factory import RentalRequestFactory


class ModuleRentalRequestFactory(RentalRequestFactory):
    """Створює заявку із залежностями композиційного кореня (заміна GuiceRentalRequestFactory)."""

    def __init__(self, module):
        if module is None:
            raise ValueError("Композиційний корінь обов'язковий.")
        self._module = module

    def create(self, event) -> RentalRequest:
        return RentalRequest(event, self._module.position_storage_service())
