import pytest_asyncio
import pytest
from app.dao.clients import LoanRequestDAO
from app.loan_request.exceptions import UrlException, MethodException
from app.loan_request.schemas import generate_trivial_schema
from app import enums
from unittest.mock import patch, AsyncMock
from app.loan_request.services.request_sender import RequestSender

URL = "/api/v1.0/loanrequest-service/send/"


@pytest_asyncio.fixture(scope='function')
async def create_status(seeded_refs, session):
    status = seeded_refs.get("status")
    status.id += 1
    status.name = enums.StatusNameEnum.UNDER_REVIEW
    session.add(status)
    await session.commit()

@pytest.mark.asyncio
async def test_bad_request(client, seeded_refs, session):
    lr = seeded_refs.get("loanrequest")
    response = client.post(URL + str(lr.request_id)[:-1])
    assert response.status_code == 422



@pytest.mark.asyncio
async def test_unit_bad_url_validate_sender():
    data = {"url":"https://example.c/","method": "post",}
    with pytest.raises(UrlException) as e:
        RequestSender(data)
    assert "Invalid url:" in str(e.value)



@pytest.mark.asyncio
async def test_unit_bad_method_validate_sender():
    data = {"url":"https://example.com/","method": "pot",}
    with pytest.raises(MethodException) as e:
        RequestSender(data)
    assert "must be in ['GET', 'POST', 'PUT', 'PATCH', 'DELETE']" in str(e.value)


@pytest.mark.asyncio
@patch("app.loan_request.services.request_sender.RequestSender.get_response_or_none",
       new_callable=AsyncMock)
async def test_check_status_changed(mock ,client, seeded_refs, session, create_status):
    lr_factory = seeded_refs.get("loanrequest")

    mock.return_value = True

    resp = client.post(URL + str(lr_factory.request_id))
    schema = generate_trivial_schema({"request_id": lr_factory.request_id})(request_id=lr_factory.request_id)

    lr_db = await LoanRequestDAO().find_one_or_none(session, schema)
    assert resp.json().get("requestId") == str(lr_db.request_id)
    assert resp.json().get("status") == enums.StatusNameEnum.UNDER_REVIEW.value


@pytest.mark.asyncio
async def test_bad_status(client, seeded_refs, session):
    lr_factory = seeded_refs.get("loanrequest")
    status = seeded_refs.get("status")
    status.name = enums.StatusNameEnum.APPROVED
    session.add(status)

    filter_ = generate_trivial_schema({"request_id": lr_factory.request_id})(request_id= lr_factory.request_id)
    value_ = generate_trivial_schema({"status_id": status.id})(status_id=status.id)
    await LoanRequestDAO().update(session,filter_,value_)
    await session.commit()

    resp = client.post(URL + str(lr_factory.request_id))
    assert resp.status_code == 400
    assert resp.json().get("detail").get("message") == "Статус заявки не позволяет отправить её на рассмотрение"
