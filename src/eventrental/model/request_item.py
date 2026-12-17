from __future__ import annotations

from eventrental.model.availability_status import AvailabilityStatus


class RequestItem:
    """Позиція заявки на конкретний тип обладнання."""

    def __init__(self, equipment, requested_quantity: int = 1):
        """Кількість за замовчуванням дорівнює одному (аналог перевантаженого конструктора)."""
        if equipment is None:
            raise ValueError("Обладнання не вибране.")
        if requested_quantity < 1:
            raise ValueError("Кількість має бути не менше одного.")
        self._equipment = equipment
        self._requested_quantity = requested_quantity
        self.availability_status = AvailabilityStatus.UNAVAILABLE

    @property
    def equipment(self):
        return self._equipment

    @property
    def requested_quantity(self) -> int:
        return self._requested_quantity
