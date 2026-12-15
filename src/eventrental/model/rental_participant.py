from abc import ABC, abstractmethod


class RentalParticipant(ABC):
    def __init__(self, participant_id: str, name: str):
        if not isinstance(participant_id, str) or not participant_id.strip():
            raise ValueError("Ідентифікатор учасника обов'язковий.")
        self.id = participant_id
        self.name = name

    @abstractmethod
    def get_role_name(self) -> str:
        raise NotImplementedError

    def get_participant_description(self, include_name: bool | None = None) -> str:
        if include_name is None:
            return self.name
        return f"{self.get_role_name()}: {self.name}" if include_name else self.get_role_name()
