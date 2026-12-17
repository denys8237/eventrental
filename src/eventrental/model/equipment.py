from __future__ import annotations


def _blank(value) -> bool:
    return not isinstance(value, str) or not value.strip()


class Equipment:
    """Тип обладнання та його конкретні одиниці."""

    def __init__(self, id: str, name: str, category: str | None):
        if _blank(id):
            raise ValueError("Ідентифікатор обладнання обов'язковий.")
        if _blank(name):
            raise ValueError("Назва обладнання обов'язкова.")
        self._id = id
        self._name = name
        self._category = category
        self._items = []

    @property
    def id(self) -> str:
        return self._id

    @property
    def name(self) -> str:
        return self._name

    @property
    def category(self) -> str | None:
        return self._category

    @property
    def items(self) -> tuple:
        return tuple(self._items)

    def add_item(self, item) -> None:
        item.equipment = self
        self._items.append(item)
