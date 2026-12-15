from eventrental.model.availability_status import AvailabilityStatus


class RequestItem:
    def __init__(self, equipment, requested_quantity: int = 1):
        if equipment is None:
            raise ValueError("Обладнання не вибране.")
        if requested_quantity < 1:
            raise ValueError("Кількість має бути не менше одного.")
        self.equipment = equipment
        self.requested_quantity = requested_quantity
        self.availability_status = AvailabilityStatus.UNAVAILABLE

    def set_availability_status(self, availability_status):
        self.availability_status = availability_status
