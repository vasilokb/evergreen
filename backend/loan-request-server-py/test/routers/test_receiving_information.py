import pytest

URL = '/api/v1.0/loanrequest-service/search/'


@pytest.mark.asyncio
async def test_status_code(client, seeded_refs):
    request_id = seeded_refs.get("loanrequest").request_id
    response = client.get(URL + str(request_id))
    assert response.status_code == 200


@pytest.mark.asyncio
async def test_bad_uuid_request(client, seeded_refs):
    request_id = str(seeded_refs.get("loanrequest").request_id)
    request_id = request_id[:-1]
    response = client.get(URL + request_id)
    assert response.status_code == 422


@pytest.mark.asyncio
async def test_receiving_information(client, seeded_refs):
    request_id = str(seeded_refs.get("loanrequest").request_id)
    amount = str(seeded_refs.get("loanrequest").amount)
    response = client.get(URL + request_id)

    assert response.json().get("requestId") == request_id
    assert response.json().get("amount") == amount
