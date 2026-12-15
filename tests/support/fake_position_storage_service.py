from eventrental.service.position_storage import PositionStorageException, RequestPositionRow


class FakePositionStorageService:
    def __init__(self):
        self.rows = []
        self.fail_next_save = None
        self.fail_reads = None
        self.fail_next_update = None
        self.fail_next_delete = None

    def prepare_current_data_set(self):
        pass

    def save_position(self, request, position):
        if self.fail_next_save is not None:
            message, self.fail_next_save = self.fail_next_save, None
            raise PositionStorageException(message)
        self.rows.append(RequestPositionRow(
            str(request.request_id),
            position.equipment_code,
            position.equipment_name,
            position.requested_quantity,
            getattr(position.availability_status, "value", position.availability_status),
        ))

    def read_positions(self):
        if self.fail_reads is not None:
            raise PositionStorageException(self.fail_reads)
        return list(self.rows)

    def update_position(self, equipment_code, position):
        if self.fail_next_update is not None:
            message, self.fail_next_update = self.fail_next_update, None
            raise PositionStorageException(message)
        for index, row in enumerate(self.rows):
            if row.equipment_code == equipment_code:
                self.rows[index] = RequestPositionRow(
                    row.rental_request_id,
                    equipment_code,
                    position.equipment_name,
                    position.requested_quantity,
                    getattr(position.availability_status, "value", position.availability_status),
                )
                return
        raise PositionStorageException("Позицію не знайдено.")

    def delete_position(self, equipment_code):
        if self.fail_next_delete is not None:
            message, self.fail_next_delete = self.fail_next_delete, None
            raise PositionStorageException(message)
        before = len(self.rows)
        self.rows = [row for row in self.rows if row.equipment_code != equipment_code]
        if len(self.rows) == before:
            raise PositionStorageException("Позицію не знайдено.")
