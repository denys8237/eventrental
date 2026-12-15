from dataclasses import dataclass
from datetime import date, timedelta


@dataclass(frozen=True)
class Event:
    name: str
    event_date: date = date.today() + timedelta(days=30)
