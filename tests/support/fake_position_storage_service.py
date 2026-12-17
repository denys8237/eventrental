"""Тестова підставна реалізація збереження позицій у пам'яті (без SQLite)."""
from __future__ import annotations

from eventrental.service.position_storage_exception import PositionStorageException
from eventrental.service.position_storage_service import PositionStorageService
from eventrental.service.request_position_row import RequestPositionRow


class FakePositionStorageService(PositionStorageService):
    def __init__(self):
        self._rows: list[RequestPositionRow] = []
        self._save_failure: Exception | None = None
        self._read_failure: Exception | None = None
        self._update_failure: Exception | None = None
        self._delete_failure: Exception | None = None

    def prepare_current_data_set(self) -> None:
        """Підготовка не очищає збережені рядки."""

    def save_position(self, request, position) -> None:
        if self._save_failure is not None:
            failure, self._save_failure = self._save_failure, None
            raise failure
        self._rows.append(RequestPositionRow(
            str(request.id), position.equipment.id, position.equipment.name,
            position.requested_quantity, position.availability_status.name))

    def read_positions(self) -> list[RequestPositionRow]:
        if self._read_failure is not None:
            raise self._read_failure
        return list(self._rows)

    def update_position(self, equipment_code: str, position) -> None:
        if self._update_failure is not None:
            failure, self._update_failure = self._update_failure, None
            raise failure
        for index, row in enumerate(self._rows):
            if row.equipment_code == equipment_code:
                self._rows[index] = RequestPositionRow(
                    row.rental_request_id, equipment_code, position.equipment.name,
                    position.requested_quantity, position.availability_status.name)
                return
        raise PositionStorageException("Позицію не знайдено.")

    def delete_position(self, equipment_code: str) -> None:
        if self._delete_failure is not None:
            failure, self._delete_failure = self._delete_failure, None
            raise failure
        remaining = [row for row in self._rows if row.equipment_code != equipment_code]
        if len(remaining) == len(self._rows):
            raise PositionStorageException("Позицію не знайдено.")
        self._rows = remaining

    def fail_next_save(self, message: str) -> None:
        self._save_failure = PositionStorageException(message)

    def fail_reads(self, message: str) -> None:
        self._read_failure = PositionStorageException(message)

    def fail_reads_unexpectedly(self, message: str) -> None:
        self._read_failure = RuntimeError(message)

    def fail_next_update(self, message: str) -> None:
        self._update_failure = PositionStorageException(message)

    def fail_next_delete(self, message: str) -> None:
        self._delete_failure = PositionStorageException(message)
