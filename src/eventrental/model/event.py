from dataclasses import dataclass, field
from datetime import date, timedelta


@dataclass(frozen=True)
class Event:
    name: str
    location: str = "Київ"
    event_date: date = field(default_factory=lambda: date.today() + timedelta(days=30))

    def __post_init__(self):
        if not isinstance(self.name, str) or not self.name.strip():
            raise ValueError("Назва заходу не може бути порожньою.")
        if not isinstance(self.location, str) or not self.location.strip():
            raise ValueError("Місце проведення не може бути порожнім.")
        if self.event_date is None:
            raise ValueError("Дата заходу обов'язкова.")
