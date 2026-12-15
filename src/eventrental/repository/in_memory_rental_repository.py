class InMemoryRentalRepository:
    def __init__(self):
        self._requests = {}
        self._equipment_by_id = {}

    def add_equipment(self, equipment):
        self._equipment_by_id[equipment.equipment_id] = equipment

    def save(self, request):
        self._requests[request.request_id] = request
        return request

    def find_by_id(self, request_id):
        return self._requests.get(request_id)

    def find_all(self):
        return list(self._requests.values())

    def find_equipment_by_id(self, equipment_id):
        return self._equipment_by_id.get(equipment_id)

    def find_item_by_id(self, item_id):
        return next((item for equipment in self._equipment_by_id.values()
                     for item in equipment.items if item.item_id == item_id), None)

    def find_all_equipment(self):
        return list(self._equipment_by_id.values())
