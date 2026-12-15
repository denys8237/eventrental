from enum import Enum


class EquipmentItemStatus(str, Enum):
    AVAILABLE = "AVAILABLE"
    RESERVED = "RESERVED"
    IN_USE = "IN_USE"
    DAMAGED = "DAMAGED"
