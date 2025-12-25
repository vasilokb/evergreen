import pytest
from app.dao.clients import PurposeDAO
from app.loan_request.services.transfer_of_purpose_service import get_purpose_list_or_none

URL = '/api/v1.0/loanrequest-service/purposes/'


@pytest.mark.asyncio
async def test_response_transfer_of_purpose(client, seeded_refs):
    one_purpose = seeded_refs.get("purpose")
    response = client.get(URL)
    assert response.status_code == 200
    assert {"id":one_purpose.id,
            "description": one_purpose.description,
            "name":one_purpose.name} in response.json()


@pytest.mark.asyncio
async def test_db_transfer_of_purpose(client, seeded_refs, session):
    one_purpose = seeded_refs.get("purpose")
    purpose_from_db = await PurposeDAO().find_one_or_none_by_id(one_purpose.id, session)
    assert purpose_from_db is not None


@pytest.mark.asyncio
async def test_integration_transfer_of_pledge_not_found(client, seeded_refs, session):
    pledges = await get_purpose_list_or_none(session, PurposeDAO())
    assert len(pledges) != 0