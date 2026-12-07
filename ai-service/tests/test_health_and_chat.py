from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_chat_placeholder():
    response = client.post(
        "/api/v1/chat",
        json={"message": "What courses are offered?"},
    )
    assert response.status_code == 200
    assert "not been configured" in response.json()["answer"]
