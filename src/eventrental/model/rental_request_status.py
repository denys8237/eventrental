from enum import StrEnum


class RentalRequestStatus(StrEnum):
    """Переліки можливих станів заявки."""

    NEW = "NEW"
    EQUIPMENT_SET_READY = "EQUIPMENT_SET_READY"
    INSTALLATION_IN_PROGRESS = "INSTALLATION_IN_PROGRESS"
    AWAITING_INSPECTION = "AWAITING_INSPECTION"
    COMPLETED = "COMPLETED"
