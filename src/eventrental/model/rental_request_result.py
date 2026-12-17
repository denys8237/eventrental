from __future__ import annotations

from enum import StrEnum


class RentalRequestResult:
    """Типізований результат предметної операції над позиціями заявки."""

    class Kind(StrEnum):
        READ_SUCCESS = "READ_SUCCESS"
        POSITION_ADDED = "POSITION_ADDED"
        POSITION_UPDATED = "POSITION_UPDATED"
        POSITION_DELETED = "POSITION_DELETED"
        VALIDATION_FAILURE = "VALIDATION_FAILURE"
        NOT_FOUND = "NOT_FOUND"
        STATE_CHANGE_FORBIDDEN = "STATE_CHANGE_FORBIDDEN"
        STORAGE_FAILURE = "STORAGE_FAILURE"

    POSITION_ADDED: RentalRequestResult
    POSITION_UPDATED: RentalRequestResult
    POSITION_DELETED: RentalRequestResult
    NOT_FOUND: RentalRequestResult
    STATE_CHANGE_FORBIDDEN: RentalRequestResult
    STORAGE_FAILURE: RentalRequestResult

    def __init__(self, kind: RentalRequestResult.Kind, message: str, positions=()):
        self._kind = kind
        self._message = message
        self._positions = tuple(positions)

    @classmethod
    def read_success(cls, positions) -> RentalRequestResult:
        return cls(cls.Kind.READ_SUCCESS, "Позиції прочитано.", positions)

    @classmethod
    def validation_failure(cls, message: str) -> RentalRequestResult:
        return cls(cls.Kind.VALIDATION_FAILURE, message)

    @classmethod
    def position_not_found(cls, equipment_code: str) -> RentalRequestResult:
        return cls(cls.Kind.NOT_FOUND,
                   f"Позицію з кодом обладнання {equipment_code} не знайдено.")

    @property
    def kind(self) -> RentalRequestResult.Kind:
        return self._kind

    @property
    def message(self) -> str:
        return self._message

    @property
    def positions(self) -> tuple:
        return self._positions


_Kind = RentalRequestResult.Kind
RentalRequestResult.POSITION_ADDED = RentalRequestResult(_Kind.POSITION_ADDED, "Позицію додано.")
RentalRequestResult.POSITION_UPDATED = RentalRequestResult(_Kind.POSITION_UPDATED, "Позицію виправлено.")
RentalRequestResult.POSITION_DELETED = RentalRequestResult(_Kind.POSITION_DELETED, "Позицію видалено.")
RentalRequestResult.NOT_FOUND = RentalRequestResult(_Kind.NOT_FOUND, "Позицію не знайдено.")
RentalRequestResult.STATE_CHANGE_FORBIDDEN = RentalRequestResult(
    _Kind.STATE_CHANGE_FORBIDDEN, "Зміну позицій можна виконувати лише у стані NEW.")
RentalRequestResult.STORAGE_FAILURE = RentalRequestResult(_Kind.STORAGE_FAILURE, "Не вдалося змінити дані.")
del _Kind
