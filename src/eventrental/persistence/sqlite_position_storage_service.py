from __future__ import annotations

import sqlite3

from eventrental.service.position_storage_exception import PositionStorageException
from eventrental.service.position_storage_service import PositionStorageService
from eventrental.service.request_position_row import RequestPositionRow


class SQLitePositionStorageService(PositionStorageService):
    """Сервіс sqlite3 для єдиного SQLite-зв'язку позиції заявки."""

    def __init__(self, connection: sqlite3.Connection):
        if connection is None:
            raise ValueError("З'єднання SQLite обов'язкове.")
        self._connection = connection

    def prepare_current_data_set(self) -> None:
        try:
            with self._connection:
                self._connection.execute(
                    "CREATE TABLE IF NOT EXISTS request_positions ("
                    "rental_request_id TEXT NOT NULL, "
                    "equipment_code TEXT NOT NULL, "
                    "equipment_name TEXT NOT NULL, "
                    "requested_quantity INTEGER NOT NULL, "
                    "availability_status TEXT NOT NULL, "
                    "PRIMARY KEY (rental_request_id, equipment_code), "
                    "CHECK (length(equipment_code) > 0), "
                    "CHECK (length(equipment_name) > 0), "
                    "CHECK (requested_quantity > 0), "
                    "CHECK (availability_status IN ('AVAILABLE','PARTIALLY_AVAILABLE','UNAVAILABLE'))"
                    ")")
        except sqlite3.Error as error:
            raise PositionStorageException("Не вдалося підготувати сховище SQLite.") from error

    def save_position(self, request, position) -> None:
        sql = ("INSERT INTO request_positions "
               "(rental_request_id,equipment_code,equipment_name,requested_quantity,availability_status) "
               "VALUES (?,?,?,?,?)")
        try:
            with self._connection:
                self._connection.execute(sql, (
                    str(request.id),
                    position.equipment.id,
                    position.equipment.name,
                    position.requested_quantity,
                    position.availability_status.name,
                ))
        except sqlite3.Error as error:
            raise PositionStorageException(str(error)) from error

    def read_positions(self) -> list[RequestPositionRow]:
        sql = ("SELECT rental_request_id,equipment_code,equipment_name,requested_quantity,"
               "availability_status FROM request_positions ORDER BY equipment_code")
        try:
            return [RequestPositionRow(*row) for row in self._connection.execute(sql).fetchall()]
        except sqlite3.Error as error:
            raise PositionStorageException("Не вдалося прочитати позиції зі SQLite.") from error

    def update_position(self, equipment_code: str, position) -> None:
        sql = ("UPDATE request_positions SET equipment_name=?, requested_quantity=?, "
               "availability_status=? WHERE equipment_code=?")
        try:
            with self._connection:
                cursor = self._connection.execute(sql, (
                    position.equipment.name,
                    position.requested_quantity,
                    position.availability_status.name,
                    equipment_code,
                ))
        except sqlite3.Error as error:
            raise PositionStorageException("Не вдалося оновити позицію у SQLite.") from error
        if cursor.rowcount == 0:
            raise PositionStorageException("Сховище не оновило позицію.")

    def delete_position(self, equipment_code: str) -> None:
        try:
            with self._connection:
                cursor = self._connection.execute(
                    "DELETE FROM request_positions WHERE equipment_code=?", (equipment_code,))
        except sqlite3.Error as error:
            raise PositionStorageException("Не вдалося видалити позицію зі SQLite.") from error
        if cursor.rowcount == 0:
            raise PositionStorageException("Сховище не видалило позицію.")
