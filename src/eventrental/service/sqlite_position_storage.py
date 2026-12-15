from __future__ import annotations

import sqlite3
from pathlib import Path

from eventrental.service.position_storage import RequestPositionRow
from eventrental.service.position_storage import PositionStorageException


class SQLitePositionStorageService:
    def __init__(self, db_path: str | Path):
        self.db_path = Path(db_path)
        self.db_path.parent.mkdir(parents=True, exist_ok=True)

    def _connect(self):
        return sqlite3.connect(self.db_path)

    def prepare_current_data_set(self) -> None:
        try:
            with self._connect() as connection:
                connection.execute(
                    """CREATE TABLE IF NOT EXISTS request_positions (
                    rental_request_id TEXT NOT NULL,
                    equipment_code TEXT NOT NULL,
                    equipment_name TEXT NOT NULL,
                    requested_quantity INTEGER NOT NULL,
                    availability_status TEXT NOT NULL,
                    PRIMARY KEY (rental_request_id, equipment_code),
                    CHECK (length(equipment_code) > 0),
                    CHECK (length(equipment_name) > 0),
                    CHECK (requested_quantity > 0),
                    CHECK (availability_status IN ('AVAILABLE','PARTIALLY_AVAILABLE','UNAVAILABLE'))
                    )"""
                )
        except sqlite3.Error as exc:
            raise PositionStorageException("Не вдалося підготувати сховище SQLite.") from exc

    def read_positions(self) -> list[RequestPositionRow]:
        try:
            with self._connect() as connection:
                rows = connection.execute(
                    """SELECT rental_request_id,equipment_code,equipment_name,
                    requested_quantity,availability_status
                    FROM request_positions ORDER BY equipment_code"""
                ).fetchall()
            return [RequestPositionRow(*row) for row in rows]
        except sqlite3.Error as exc:
            raise PositionStorageException("Не вдалося прочитати позиції зі SQLite.") from exc

    def save_position(self, request, position) -> None:
        try:
            with self._connect() as connection:
                connection.execute(
                    """INSERT INTO request_positions
                    (rental_request_id,equipment_code,equipment_name,requested_quantity,availability_status)
                    VALUES (?,?,?,?,?)""",
                    (
                        str(request.request_id),
                        position.equipment_code,
                        position.equipment_name,
                        position.requested_quantity,
                        getattr(position.availability_status, "value", position.availability_status),
                    ),
                )
        except sqlite3.Error as exc:
            raise PositionStorageException(str(exc)) from exc

    def update_position(self, equipment_code: str, position) -> None:
        try:
            with self._connect() as connection:
                cursor = connection.execute(
                    """UPDATE request_positions
                    SET equipment_name=?, requested_quantity=?, availability_status=?
                    WHERE equipment_code=?""",
                    (
                        position.equipment_name,
                        position.requested_quantity,
                        getattr(position.availability_status, "value", position.availability_status),
                        equipment_code,
                    ),
                )
                if cursor.rowcount == 0:
                    raise PositionStorageException("Сховище не оновило позицію.")
        except sqlite3.Error as exc:
            raise PositionStorageException("Не вдалося оновити позицію у SQLite.") from exc

    def delete_position(self, equipment_code: str) -> None:
        try:
            with self._connect() as connection:
                cursor = connection.execute(
                    "DELETE FROM request_positions WHERE equipment_code=?",
                    (equipment_code,),
                )
                if cursor.rowcount == 0:
                    raise PositionStorageException("Сховище не видалило позицію.")
        except sqlite3.Error as exc:
            raise PositionStorageException("Не вдалося видалити позицію зі SQLite.") from exc
