from fastapi import HTTPException
from typing import List
from uuid import UUID
from sqlalchemy.ext.asyncio import AsyncSession
from pydantic import BaseModel

import pytest
import pytest_asyncio

from app.dao.base import BaseDAO
from app.dao.clients import SubRequestDAO
from app.loan_request.schemas import SubrequestReq
from app.loan_request.services.service_creating_loan_subrequest import LoanSubRequestService

URL = "/api/v1.0/loanrequest-service/subrequest"


class FakeDAOForUnitTests(BaseDAO['FakeDAOForUnitTests']):

    @classmethod
    async def find_one_or_none_by_id(cls, data_id: int | UUID, session: AsyncSession):
        return 1

    @classmethod
    async def find_one_or_none(cls, session: AsyncSession, filters: BaseModel):
        return 1

    @classmethod
    async def find_all(cls, session: AsyncSession, filters: BaseModel | None):
        return 1

    @classmethod
    async def add(cls, session: AsyncSession, values: BaseModel):
        return 1

    @classmethod
    async def add_many(cls, session: AsyncSession, values: list[BaseModel]):
        return 1

    @classmethod
    async def delete_many(cls, session: AsyncSession, filters: BaseModel):
        return 1

    @classmethod
    async def update(cls, session: AsyncSession, filters: BaseModel, values: BaseModel):
        return 1

    @classmethod
    async def delete(cls, session: AsyncSession, filters: BaseModel):
        return 1

    @classmethod
    async def count(cls, session: AsyncSession, filters: BaseModel | None = None):
        return 1

    @classmethod
    async def bulk_update(cls, session: AsyncSession, records: List[BaseModel]):
        return 1

    @classmethod
    async def find_all_by_like_option_or_none(cls, session: AsyncSession, filters: BaseModel | dict):
        return 1


@pytest_asyncio.fixture(scope="function")
def get_sub_request_with_fake_dao(session):
    return LoanSubRequestService(session=session, dao=FakeDAOForUnitTests())


@pytest_asyncio.fixture(scope="function")
def payload(seeded_refs):
    sr_factory = seeded_refs.get('subrequest')
    loan_request_factory = seeded_refs.get('loanrequest')

    payload = {"mainRequestId": sr_factory.sub_request_id,
               "takenAmount": float(sr_factory.take_amount),
               "requestId": str(loan_request_factory.request_id),
               "comment": sr_factory.comment}
    return {"payload": payload,
            "sr_factory": sr_factory,
            "loan_request_factory": loan_request_factory}


@pytest.mark.asyncio
async def test_unit_insert_new_sub_request(get_sub_request_with_fake_dao, payload):
    sr = get_sub_request_with_fake_dao
    sr._request = SubrequestReq(**payload.get('payload'))
    assert await sr.insert_new_sub_request(0) is True


@pytest.mark.asyncio
async def test_unit_bad_insert_new_sub_request(get_sub_request_with_fake_dao, payload):
    exc = HTTPException(status_code=500, detail="Test Error")
    sr = get_sub_request_with_fake_dao
    payload_new = payload.get('payload')
    payload_new['requestId'] = '1232'
    sr._request = SubrequestReq(**payload_new)

    def f(*args, **kwargs):
        raise exc

    sr._dao.add = f

    with pytest.raises(HTTPException) as e:
        await sr.insert_new_sub_request(0)
        assert e.value == "Test Error"


@pytest.mark.asyncio
async def test_unit_remove_sub_request_by_id(get_sub_request_with_fake_dao, payload):
    sr = await get_sub_request_with_fake_dao.remove_sub_request_by_id("1")
    assert sr is True


@pytest.mark.asyncio
async def test_integration_bad_find_all_sub_requests(session, payload):
    sr = LoanSubRequestService(session=session,
                               dao=SubRequestDAO(),
                               request=SubrequestReq(**payload.get('payload')))

    sr._request.sub_request_id = 1
    assert await sr.get_all_sub_requests_by_sub_request_id_or_none() is None


@pytest.mark.asyncio
async def test_integration_find_all_sub_requests(session, payload):
    sr = LoanSubRequestService(session=session,
                               dao=SubRequestDAO(),
                               request=SubrequestReq(**payload.get('payload')))

    answer = await sr.get_all_sub_requests_by_sub_request_id_or_none()
    assert sr._request.sub_request_id in [i.sub_request_id for i in answer]


@pytest.mark.asyncio
async def test_add_remove_status_code(client, payload):
    resp = client.post(URL, json=payload.get('payload'))
    assert resp.status_code == 201


@pytest.mark.asyncio
async def test_add_remove_db_write(client, session, payload):
    sr_factory = payload.get('sr_factory')

    resp = client.post(URL, json=payload.get('payload'))

    db_resp = await SubRequestDAO().find_one_or_none_by_id(sr_factory.id, session=session)
    assert db_resp is not None
    assert resp.json().get("message") == "Ваша заявка успешно создана."


@pytest.mark.asyncio
async def test_check_number(client, session, payload):
    sr_factory = payload.get('sr_factory')

    client.post(URL, json=payload.get('payload'))
    client.post(URL, json=payload.get('payload'))
    client.post(URL, json=payload.get('payload'))

    db_resp = await SubRequestDAO().find_all_by_like_option_or_none(session=session,
                                                                    filters={
                                                                        "sub_request_id": sr_factory.sub_request_id})

    assert "2" in [i.sub_request_id.split("_")[-1] for i in db_resp if "_" in i.sub_request_id]


@pytest.mark.asyncio
async def test_validation(client, payload):
    payload.get('payload')["mainRequestId"] = 123

    resp = client.post(URL, json=payload.get('payload'))
    assert resp.status_code == 422


@pytest.mark.asyncio
async def test_bad_request(client, payload):
    payload.get("payload")["requestId"] = payload.get("payload").get("requestId")[:1]
    resp = client.post(URL, json=payload.get('payload'))

    assert resp.status_code == 404
    assert resp.json().get("detail").get("message") == "Loan request not found"


@pytest.mark.asyncio
async def test_delete(client, session, payload):
    sr_factory = payload.get('sr_factory')

    resp = client.delete(URL + '/' + str(sr_factory.id))
    db_resp = await SubRequestDAO().find_one_or_none_by_id(sr_factory.id, session=session)

    assert db_resp is None
    assert resp.status_code == 204
