from typing import Protocol


class RentalRequestFactory(Protocol):
    def create(self, event): ...
