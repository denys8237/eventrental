from dataclasses import dataclass
from enum import Enum


class ResultKind(str, Enum):
    READ_SUCCESS = "READ_SUCCESS"
    SUCCESS = "SUCCESS"
    VALIDATION_FAILURE = "VALIDATION_FAILURE"
    NOT_FOUND = "NOT_FOUND"
    STATE_CHANGE_FORBIDDEN = "STATE_CHANGE_FORBIDDEN"
    STORAGE_FAILURE = "STORAGE_FAILURE"
    POSITION_ADDED = "POSITION_ADDED"
    POSITION_UPDATED = "POSITION_UPDATED"
    POSITION_DELETED = "POSITION_DELETED"


@dataclass(frozen=True)
class RentalRequestResult:
    kind: ResultKind
    message: str = ""
    positions: tuple = ()

    @classmethod
    def success(cls, message: str) -> "RentalRequestResult":
        return cls(ResultKind.SUCCESS, message)

    @classmethod
    def validation_failure(cls, message: str) -> "RentalRequestResult":
        return cls(ResultKind.VALIDATION_FAILURE, message)
