from __future__ import annotations

from datetime import date


def _blank(value) -> bool:
    return not isinstance(value, str) or not value.strip()


class Event:
    """Опис заходу та місця його проведення."""

    def __init__(self, name: str, location: str, event_date: date):
        if _blank(name):
            raise ValueError("Назва заходу не може бути порожньою.")
        if _blank(location):
            raise ValueError("Місце проведення не може бути порожнім.")
        if event_date is None:
            raise ValueError("Дата заходу обов'язкова.")
        self._name = name
        self._location = location
        self._event_date = event_date

    @property
    def name(self) -> str:
        return self._name

    @property
    def location(self) -> str:
        return self._location

    @property
    def event_date(self) -> date:
        return self._event_date

    def __eq__(self, other) -> bool:
        if self is other:
            return True
        if not isinstance(other, Event):
            return NotImplemented
        return (self._name, self._location, self._event_date) == (
            other._name, other._location, other._event_date)

    def __hash__(self) -> int:
        return hash((self._name, self._location, self._event_date))
