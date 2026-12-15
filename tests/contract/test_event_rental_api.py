import asyncio
from httpx import ASGITransport, AsyncClient

from eventrental.main import create_app


def test_get_empty(tmp_path):
    async def scenario():
        app = create_app(tmp_path / "eventrental.db")
        transport = ASGITransport(app=app)
        async with AsyncClient(transport=transport, base_url="http://test") as client:
            return await client.get("/api/EventRental")
    response = asyncio.run(scenario())
    assert response.status_code == 200
    assert response.json() == {"positions": []}


def test_post_get_put_delete(tmp_path):
    async def scenario():
        app = create_app(tmp_path / "eventrental.db")
        transport = ASGITransport(app=app)
        async with AsyncClient(transport=transport, base_url="http://test") as client:
            posted = await client.post(
                "/api/EventRental",
                json={"equipmentCode": "CHAIR", "equipmentName": "Стілець", "requestedQuantity": 10, "availabilityStatus": "AVAILABLE"},
            )
            listed = await client.get("/api/EventRental")
            updated = await client.put(
                "/api/EventRental/CHAIR",
                json={"equipmentName": "Новий стілець", "requestedQuantity": 5, "availabilityStatus": "UNAVAILABLE"},
            )
            deleted = await client.delete("/api/EventRental/CHAIR")
            return posted, listed, updated, deleted
    posted, listed, updated, deleted = asyncio.run(scenario())
    assert posted.status_code == 201
    assert posted.json() == {"message": "Позицію додано."}
    assert listed.status_code == 200
    assert listed.json()["positions"][0]["equipmentCode"] == "CHAIR"
    assert updated.status_code == 200
    assert deleted.status_code == 200
