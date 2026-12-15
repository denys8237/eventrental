from dataclasses import dataclass
from typing import Any


@dataclass(frozen=True)
class EventRentalWebResponse:
    status_code: int
    data: dict[str, Any]

    def __iter__(self):
        yield self.status_code
        yield self.data
