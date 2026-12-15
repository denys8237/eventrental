from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_status import RentalRequestStatus
from eventrental.model.request_position import RequestPosition
from eventrental.service.operation_result import OperationResult
from eventrental.service.position_storage import PositionStorageException


class RentalRequestService:
    def __init__(self, request_repository, equipment_repository, rental_request_factory):
        if rental_request_factory is None:
            raise ValueError("Фабрика заявок обов'язкова.")
        self.request_repository = request_repository
        self.equipment_repository = equipment_repository
        self.rental_request_factory = rental_request_factory

    def create_request(self, event):
        try:
            create_request = getattr(self.rental_request_factory, "create", self.rental_request_factory)
            request = create_request(event)
            if len(self.request_repository.find_all()) >= 1000:
                return OperationResult.failure("Досягнуто навчальний ліміт заявок.")
            self.request_repository.save(request)
            return OperationResult.success(f"Заявку створено. Номер: {request.request_id}")
        except (RuntimeError, ValueError) as exc:
            return OperationResult.failure(str(exc))

    def find_by_id(self, request_id):
        return self.request_repository.find_by_id(request_id)

    def add_position(self, request, equipment_id: str, quantity: int):
        if request is None:
            return OperationResult.failure("Заявку не знайдено.")
        if request.status != RentalRequestStatus.NEW:
            return OperationResult.failure("Позиції можна змінювати лише для нової заявки.")
        equipment = self.equipment_repository.find_equipment_by_id(equipment_id)
        if equipment is None:
            return OperationResult.failure("Тип обладнання не знайдено.")
        if any(position.equipment.equipment_id == equipment_id for position in request.positions):
            return OperationResult.failure("Цей тип обладнання вже додано до заявки.")
        try:
            request.add_position(RequestPosition(equipment, quantity))
            return OperationResult.success("Позицію додано.")
        except (ValueError, RuntimeError, PositionStorageException) as exc:
            if isinstance(exc, PositionStorageException):
                return OperationResult.failure(f"Не вдалося зберегти позицію заявки: {exc}")
            return OperationResult.failure(str(exc))
