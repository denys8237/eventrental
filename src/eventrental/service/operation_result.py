from dataclasses import dataclass


@dataclass(frozen=True)
class OperationResult:
    succeeded: bool
    message: str

    @classmethod
    def success(cls, message: str):
        return cls(True, message)

    @classmethod
    def failure(cls, message: str):
        return cls(False, message)

    def is_success(self):
        return self.succeeded
