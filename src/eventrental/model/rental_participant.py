from __future__ import annotations

from abc import ABC, abstractmethod


class RentalParticipant(ABC):
    """Абстрактний учасник предметної області зі спільними даними ролі."""

    def __init__(self, id: str, name: str):
        if not isinstance(id, str) or not id.strip():
            raise ValueError("Ідентифікатор учасника обов'язковий.")
        self._id = id
        self._name = name

    @property
    def id(self) -> str:
        return self._id

    @property
    def name(self) -> str:
        return self._name

    @property
    @abstractmethod
    def role_name(self) -> str:
        """Назва ролі учасника."""

    def get_participant_description(self, include_name: bool | None = None) -> str:
        """Без аргументу повертає назву учасника (аналог двох перевантажених форм Java)."""
        if include_name is None:
            return self._name
        return f"{self.role_name}: {self._name}" if include_name else self.role_name
