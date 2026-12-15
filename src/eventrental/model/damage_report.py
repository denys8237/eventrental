from datetime import datetime
from uuid import uuid4


class DamageReport:
    def __init__(self, request, item, description: str):
        if request is None or item is None:
            raise ValueError("Заявка та одиниця обов'язкові.")
        if not isinstance(description, str) or not description.strip():
            raise ValueError("Опис пошкодження не може бути порожнім.")
        self.id = uuid4()
        self.request = request
        self.item = item
        self.description = description
        self.reported_at = datetime.now()
