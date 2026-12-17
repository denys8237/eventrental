from enum import StrEnum


class AvailabilityStatus(StrEnum):
    """Результат перевірки доступності позиції."""

    AVAILABLE = "AVAILABLE"
    PARTIALLY_AVAILABLE = "PARTIALLY_AVAILABLE"
    UNAVAILABLE = "UNAVAILABLE"
