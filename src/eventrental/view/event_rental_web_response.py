from __future__ import annotations

from dataclasses import dataclass
from typing import Any


@dataclass(frozen=True)
class EventRentalWebResponse:
    """Нейтральна HTTP-відповідь без знань FastAPI."""

    status_code: int
    data: dict[str, Any]
