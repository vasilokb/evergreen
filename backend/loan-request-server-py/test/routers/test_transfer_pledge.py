import pytest
from app.dao.clients import PledgeDAO
from app.loan_request.services.transfer_of_pledges_service import get_pledges_list_or_none

URL = '/api/v1.0/loanrequest-service/pledges/'


@pytest.mark.asyncio
async def test_response_transfer_of_pledge(client, seeded_refs):
    one_purpose = seeded_refs.get("pledge")
    response = client.get(URL)
    assert response.status_code == 200
    assert response.json().__class__ is list
    assert {"id":one_purpose.id,
            "description": one_purpose.description,
            "name":one_purpose.name} in response.json()


@pytest.mark.asyncio
async def test_db_transfer_of_pledge(client, seeded_refs, session):
    one_purpose = seeded_refs.get("pledge")
    purpose_from_db = await PledgeDAO().find_one_or_none_by_id(one_purpose.id, session)
    assert purpose_from_db is not None


@pytest.mark.asyncio
async def test_integration_transfer_of_pledge_not_found(client, seeded_refs, session):
    pledges = await get_pledges_list_or_none(session, PledgeDAO())
    assert len(pledges) != 0
