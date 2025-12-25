import pytest
import jwt
from app.dao.client import AccountDAO
from app.config import settings
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


@pytest.mark.asyncio
async def test_forbidden_status_changer():
    data = {"status": "ACTIVE"}
    response = client.patch("/api/auth/v1.0/employees/dc04ed0b-ff9c-46ec-b6c6-caa5ceb1ee2c/status", json=data)
    assert response.status_code == 403


@pytest.mark.asyncio
async def test_validate_status_changer():
    data = {"status": "test_active"}
    test_jwt = jwt.encode(payload=data, key=settings.JWT_SECRET, algorithm=settings.JWT_ALGORITHM)
    response = client.patch("/api/auth/v1.0/employees/dc04ed0b-ff9c-46ec-b6c6-caa5ceb1ee2c/status",
                            json=data,
                            headers={"Authorization": f"Bearer {test_jwt}"}
                            )
    assert response.status_code == 422


@pytest.mark.asyncio
async def test_successful_status_changer(seeded_refs, session):
    data = {"status": "BLOCKED"}
    test_account_id = seeded_refs.get("account").id
    test_jwt = jwt.encode(payload=data, key=settings.JWT_SECRET, algorithm=settings.JWT_ALGORITHM)

    headers = {"Authorization": f"Bearer {test_jwt}"}

    response = client.patch(f"/api/auth/v1.0/employees/{test_account_id}/status",
                            json=data,
                            headers=headers)

    new_row = await AccountDAO().find_one_or_none_by_id(test_account_id, session)

    assert new_row.id == test_account_id
    assert new_row.status == data.get("status")
    assert response.status_code == 200
    assert response.json() == {"message": "Статус обновлен"}
