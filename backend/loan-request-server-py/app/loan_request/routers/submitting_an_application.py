import uuid
from fastapi import HTTPException, APIRouter, Request
from fastapi.responses import JSONResponse
from sqlalchemy.ext.asyncio import AsyncSession
from app.enums import StatusNameEnum
from app.dao.clients import LoanRequestDAO, StatusDAO
from app.dao.session_maker import SessionDep
from app.loan_request.services.request_sender import RequestSender
from app.loan_request.services.submitting_an_application_service import LoanRequestService

router = APIRouter(prefix='/send')

API_EXCEPTION = HTTPException(500,
                              {"message": "Ошибка сервера. Повторите попытку позже."})
BAD_LOAN_REQUEST = HTTPException(404,
                                 {"message": "Сервер не может найти данные согласно запросу"})
BAD_STATUS = HTTPException(400, {"message": "Статус заявки не позволяет отправить её на рассмотрение"})

URL_ORCHESTRATOR = f'https://api.com/v1.0/loanrequest/start-approval/'


@router.post(path='/{request_id}',
             status_code=200,
             summary='Отправка заявки на рассмотрение кредита ЮЛ')
async def submitting_application(app: Request,
                                 request_id: uuid.UUID,
                                 session: AsyncSession = SessionDep):

    url_post = URL_ORCHESTRATOR + str(request_id)

    request_data = {"url": url_post,
                    "method": "post",
                    "payload": {},
                    "cookies": {},
                    "headers": {}}

    lrservice = LoanRequestService(request_id, None, session=session, dao=LoanRequestDAO())
    sender = RequestSender(request_data, aiohttp_session=app.app.aiohttp_session)
    lrservice.set_sender(sender)

    async with session.begin():
        loan_req = await lrservice.get_loan_request_or_none()
        if loan_req is None:
            raise BAD_LOAN_REQUEST

        loan_req_status = await lrservice.get_status_of_loan_request_or_none(loan_req)
        match loan_req_status.name.value:
            case x if x != "DRAFT":
                raise BAD_STATUS
            case None:
                raise API_EXCEPTION

        new_status = await lrservice.get_status_by_name_or_none(StatusDAO(), StatusNameEnum.UNDER_REVIEW)
        if new_status is None:
            raise API_EXCEPTION

        result = await lrservice.set_new_status_or_none(loan_req, new_status)
        if result and await lrservice.send_request_to_orchestrator():
            await session.commit()
            return JSONResponse(status_code=200, content={'requestId': str(loan_req.request_id),
                                                          "status": loan_req.status.name.value})
        await session.rollback()
    raise API_EXCEPTION
