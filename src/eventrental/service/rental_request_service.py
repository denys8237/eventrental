from __future__ import annotations

from uuid import UUID

from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.service.operation_result import OperationResult
from eventrental.service.position_storage_exception import PositionStorageException


class RentalRequestService:
    """Сервіс створення та пошуку заявок."""

    def __init__(self, request_repository, equipment_repository, rental_request_factory):
        if rental_request_factory is None:
            raise ValueError("Фабрика заявок обов'язкова.")
        self._request_repository = request_repository
        self._equipment_repository = equipment_repository
        self._rental_request_factory = rental_request_factory

    def create_request(self, event) -> OperationResult:
        try:
            request = self._rental_request_factory.create(event)
            if len(self._request_repository.find_all()) >= 1000:
                return OperationResult.failure("Досягнуто навчальний ліміт заявок.")
            self._request_repository.save(request)
            return OperationResult.success(f"Заявку створено. Номер: {request.id}")
        except (ValueError, RuntimeError) as error:
            return OperationResult.failure(str(error))

    def find_by_id(self, id: UUID):
        return self._request_repository.find_by_id(id)

    def add_position(self, request, equipment_id: str, quantity: int) -> OperationResult:
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if request.status != RentalRequestStatus.NEW:
            return OperationResult.failure("Позиції можна змінювати лише для нової заявки.")
        equipment = self._equipment_repository.find_equipment_by_id(equipment_id)
        if equipment is None:
            return OperationResult.failure("Тип обладнання не знайдено.")
        if any(position.equipment.id == equipment_id for position in request.positions):
            return OperationResult.failure("Цей тип обладнання вже додано до заявки.")
        try:
            request.add_position(RequestPosition(equipment, quantity))
            return OperationResult.success("Позицію додано.")
        except PositionStorageException as error:
            return OperationResult.failure(f"Не вдалося зберегти позицію заявки: {error}")
        except ValueError as error:
            return OperationResult.failure(str(error))
