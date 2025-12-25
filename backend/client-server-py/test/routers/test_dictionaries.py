

def test_get_representative(client):
    """Тест на получение всех записей из таблицы client_representative MS Client EP 3.1.1"""
    response = client.get(url="/api/client/v1.0/clients/representative/")
    assert response.status_code == 200
    assert isinstance(response.json(), list)


def test_get_form_ownerships(client):
    """Тест на получение всех записей из таблицы form_ownership MS Client EP 3.1.2"""
    response = client.get(url="/api/client/v1.0/clients/formownerships/")
    assert response.status_code == 200
    assert isinstance(response.json(), list)


def test_get_okveds(client):
    """Тест на получение всех записей из таблицы okved MS Client EP 3.1.3"""
    response = client.get(url="/api/client/v1.0/clients/okveds/")
    assert response.status_code == 200
    assert isinstance(response.json(), list)


def test_get_business_volume(client):
    """Тест на получение всех записей таблицы business_volume MS Client EP 3.1.4"""
    response = client.get(url="/api/client/v1.0/clients/business-volume/")
    assert response.status_code == 200
    assert isinstance(response.json(), list)


def test_get_clients_list(client):
    """Тест на получение данных о клиентах EP 3.5"""
    response = client.get(url="/api/client/v1.0/clients/list/")
    assert response.status_code == 200
    assert isinstance(response.json(), dict)


def test_get_client_by_id(client, seeded_refs):
    """Тест на получение данных о клиентах по id EP 3.6"""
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
    create_client = client.post(url="/api/client/v1.0/clients/create_client/", json=payload)
    create_client_json = create_client.json()
    client_id = create_client_json["clientId"]
    response = client.get(url=f"/api/client/v1.0/clients/{client_id}/")
    assert response.status_code == 200


def test_get_client_for_bki(client, seeded_refs):
    """Тест на получение данных для БКИ по id EP 3.7"""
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
    create_client = client.post(url="/api/client/v1.0/clients/create_client/", json=payload)
    create_client_json = create_client.json()
    client_id = create_client_json["clientId"]
    response = client.get(url="/api/client/v1.0/clients/data-for-bki/", params={"clientId": client_id})
    assert response.status_code == 200


def test_get_client_by_inn(client, seeded_refs):
    """Тест на получение данных о клиентах по inn EP 3.8"""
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
    resp_find_inn = client.get("/api/client/v1.0/clients/egr/", params={"inn": payload["inn"]})
    assert resp_find_inn.status_code == 200
