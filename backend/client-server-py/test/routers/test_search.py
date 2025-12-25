def test_get_client_search(client, seeded_refs):
    """Тест на поиск клиентов через поисковую строку EP 3.4 """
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
    resp_up = client.get("/api/client/v1.0/clients/search/", params={"nameClient": "Ромашка"})
    assert resp_up.status_code == 200
    assert resp_up.json()["clients"][0]["name_client"] == "Ромашка"
    resp_up = client.get("/api/client/v1.0/clients/search/", params={"ogrn": "123456789012345"})
    assert resp_up.status_code == 200
    assert resp_up.json()["clients"][0]["ogrn"] == "123456789012345"
    resp_up = client.get("/api/client/v1.0/clients/search/", params={"inn": "123456789012"})
    assert resp_up.status_code == 200
    assert resp_up.json()["clients"][0]["inn"] == "123456789012"

