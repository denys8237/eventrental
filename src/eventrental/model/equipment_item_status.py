from enum import StrEnum


class EquipmentItemStatus(StrEnum):
    """Переліки станів конкретної одиниці обладнання."""

    AVAILABLE = "AVAILABLE"
    RESERVED = "RESERVED"
    IN_USE = "IN_USE"
    DAMAGED = "DAMAGED"
