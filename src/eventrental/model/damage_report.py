from __future__ import annotations

from datetime import datetime
from uuid import UUID, uuid4


class DamageReport:
    """Звіт про пошкодження конкретної одиниці в межах заявки."""

    def __init__(self, request, item, description: str):
        if request is None or item is None:
            raise ValueError("Заявка та одиниця обов'язкові.")
        if not isinstance(description, str) or not description.strip():
            raise ValueError("Опис пошкодження не може бути порожнім.")
        self._id = uuid4()
        self._request = request
        self._item = item
        self._description = description
        self._reported_at = datetime.now()

    @property
    def id(self) -> UUID:
        return self._id

    @property
    def request(self):
        return self._request

    @property
    def item(self):
        return self._item

    @property
    def description(self) -> str:
        return self._description

    @property
    def reported_at(self) -> datetime:
        return self._reported_at
