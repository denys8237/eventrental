"""Порт RentalRequestConcurrencyTest: атомарний R4 під паралельними створеннями."""
import threading

from eventrental.model.rental_request import RentalRequest
from eventrental.model.rental_request_result import RentalRequestResult
from eventrental.model.request_position import RequestPosition
from tests.conftest import future_event


def test_parallel_r4(sqlite_storage):
    request = RentalRequest(future_event("Конкурентний захід"), sqlite_storage)
    start = threading.Barrier(2)
    results = []

    def attempt(name):
        start.wait()
        results.append(request.add_request_position(
            RequestPosition.from_request_values("LIGHT", name, 2, "AVAILABLE")))

    threads = [threading.Thread(target=attempt, args=(name,)) for name in ("Світло", "Інше світло")]
    for thread in threads:
        thread.start()
    for thread in threads:
        thread.join()
    added = [r for r in results if r.kind == RentalRequestResult.Kind.POSITION_ADDED]
    assert len(added) == 1
    assert len(sqlite_storage.read_positions()) == 1 and len(request.positions) == 1
