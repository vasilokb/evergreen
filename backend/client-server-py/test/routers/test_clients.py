import pytest


def test_create_object(client, seeded_refs):
    """Тест на создание пользователя EP 3.1"""
    refs = seeded_refs
    payload = {
        "inn": "123456789012",
        "ogrn": "123456789012345",
        "formOwnershipId": str(refs["form"]),
        "fullNameClient": "ООО Ромашка",
        "nameClient": "Ромашка",
        "okvedId": str(refs["okved"]),
        "businessVolId": str(refs["vol"]),
        "curAccId": "12345678901234567890",
        "addressLegal": "г. Москва, ул. Пушкина, д. 1",
        "clientRepresentativeId": str(refs["rep"]),
        "managerId": "00000000-0000-0000-0000-000000000001",
        "employeeId": "00000000-0000-0000-0000-000000000002",
        "revenue": 1000000.00,
        "categoryId": str(refs["category"]),
        "telNumber": ["+79990000000", "+79990000001"],
    }
    resp = client.post("/api/client/v1.0/clients/create_client/", json=payload)
    assert resp.status_code == 200


def test_create_client_invalid_phone_number(client, seeded_refs):
    """Тест на создание пользователя EP 3.1 с неправильными номерами"""
    refs = seeded_refs
    payload = {
        "inn": "123456789012",
        "ogrn": "123456789012345",
        "formOwnershipId": str(refs["form"]),
        "fullNameClient": "ООО Ромашка",
        "nameClient": "Ромашка",
        "okvedId": str(refs["okved"]),
        "businessVolId": str(refs["vol"]),
        "curAccId": "12345678901234567890",
        "addressLegal": "г. Москва, ул. Пушкина, д. 1",
        "clientRepresentativeId": str(refs["rep"]),
        "managerId": "00000000-0000-0000-0000-000000000001",
        "employeeId": "00000000-0000-0000-0000-000000000002",
        "revenue": 1000000.00,
        "categoryId": str(refs["category"]),
        "telNumber": ["+79990000000123", "+79990000001444"],
    }
    resp = client.post("/api/client/v1.0/clients/create_client/", json=payload)
    assert resp.status_code == 422


def test_create_client_invalid_inn(client, seeded_refs):
    """Тест на создание пользователя EP 3.1 с ошибкой больше 12 цифр в инн"""
    refs = seeded_refs
    payload = {
        "inn": "1234567890123",
        "ogrn": "123456789012345",
        "formOwnershipId": str(refs["form"]),
        "fullNameClient": "ООО Ромашка",
        "nameClient": "Ромашка",
        "okvedId": str(refs["okved"]),
        "businessVolId": str(refs["vol"]),
        "curAccId": "12345678901234567890",
        "addressLegal": "г. Москва, ул. Пушкина, д. 1",
        "clientRepresentativeId": str(refs["rep"]),
        "managerId": "00000000-0000-0000-0000-000000000001",
        "employeeId": "00000000-0000-0000-0000-000000000002",
        "revenue": 1000000.00,
        "categoryId": str(refs["category"]),
        "telNumber": ["+79990000000", "+79990000001"],
    }
    resp = client.post("/api/client/v1.0/clients/create_client/", json=payload)
    assert resp.status_code == 422


def test_create_client_invalid_ogrn(client, seeded_refs):
    """Тест на создание пользователя EP 3.1 с ошибкой больше 15 цифр в инн"""
    refs = seeded_refs
    payload = {
        "inn": "123456789012",
        "ogrn": "1234567890123456",
        "formOwnershipId": str(refs["form"]),
        "fullNameClient": "ООО Ромашка",
        "nameClient": "Ромашка",
        "okvedId": str(refs["okved"]),
        "businessVolId": str(refs["vol"]),
        "curAccId": "12345678901234567890",
        "addressLegal": "г. Москва, ул. Пушкина, д. 1",
        "clientRepresentativeId": str(refs["rep"]),
        "managerId": "00000000-0000-0000-0000-000000000001",
        "employeeId": "00000000-0000-0000-0000-000000000002",
        "revenue": 1000000.00,
        "categoryId": str(refs["category"]),
        "telNumber": ["+79990000000", "+79990000001"],
    }
    resp = client.post("/api/client/v1.0/clients/create_client/", json=payload)
    assert resp.status_code == 422


def test_update_client(client, seeded_refs):
    """Тест на обновление данных пользователя EP 3.2"""
    refs = seeded_refs
    payload = {
        "inn": "123456789012",
        "ogrn": "123456789012345",
        "formOwnershipId": str(refs["form"]),
        "fullNameClient": "ООО Ромашка",
        "nameClient": "Ромашка",
        "okvedId": str(refs["okved"]),
        "businessVolId": str(refs["vol"]),
        "curAccId": "12345678901234567890",
        "addressLegal": "г. Москва, ул. Пушкина, д. 1",
        "clientRepresentativeId": str(refs["rep"]),
        "managerId": "00000000-0000-0000-0000-000000000001",
        "employeeId": "00000000-0000-0000-0000-000000000002",
        "revenue": 1000000.00,
        "categoryId": str(refs["category"]),
        "telNumber": ["+79990000000", "+79990000001"],
    }

    resp = client.post("/api/client/v1.0/clients/create_client/", json=payload)
    assert resp.status_code == 200
    client_id = resp.json()["clientId"]

    payload_update = {
        **payload,
        "inn": "123456789111",
    }

    resp_up = client.patch(f"/api/client/v1.0/clients/create_client/{client_id}", json=payload_update)
    assert resp_up.status_code == 200
    assert resp_up.json()["message"] == "Клиент успешно изменен"


@pytest.mark.parametrize("create_users", [3], indirect=True)
def test_create_three_users_update_is_active(client, create_users, is_active=False):
    """Тест на активацию/деактивацию статуса активности клиента US 3.3"""
    users = create_users
    users_id = [str(user.id) for user in users]
    payload = {
        "isActive": is_active,
        "uuid_clients": users_id,
    }
    resp = client.patch("/api/client/v1.0/clients/activation-status/", json=payload)
    assert resp.status_code == 200
