from __future__ import annotations


class OperationResult:
    """Простий результат консольної операції."""

    def __init__(self, success: bool, message: str):
        self._success = success
        self._message = message

    @classmethod
    def success(cls, message: str) -> OperationResult:
        return cls(True, message)

    @classmethod
    def failure(cls, message: str) -> OperationResult:
        return cls(False, message)

    def is_success(self) -> bool:
        return self._success

    @property
    def message(self) -> str:
        return self._message
