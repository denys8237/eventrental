from __future__ import annotations

from abc import ABC, abstractmethod


class EventRentalWebServer(ABC):
    """Запускає вебінтерфейс для переданого контролера на заданому порту."""

    @abstractmethod
    def start(self, controller, port: int) -> None: ...

    @abstractmethod
    def stop(self) -> None: ...
