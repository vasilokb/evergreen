from uuid import UUID

from fastapi import APIRouter, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from fastapi.responses import JSONResponse
from app.dao.clients import SubRequestDAO
from app.dao.session_maker import SessionDep
from app.loan_request.schemas import SubrequestReq
from app.loan_request.services.service_creating_loan_subrequest import LoanSubRequestService

router = APIRouter(prefix="/subrequest")


@router.post("/",
             status_code=201,
             summary="Создание заявки в рамках одобренного лимита"
             )
async def create_sub_request(request_body: SubrequestReq, session: AsyncSession = SessionDep):
    api_exception = HTTPException(500,
                                  {"message": "Ошибка сервера. Повторите попытку позже."})

    bad_request_id_exception = HTTPException(404,
                                             {"message": "Loan request not found"})

    sub_request = LoanSubRequestService(session=session, dao=SubRequestDAO(), request=request_body)


    exist_srs_with_that_id = await sub_request.get_all_sub_requests_by_sub_request_id_or_none()
    if exist_srs_with_that_id is None:
        raise api_exception

    last_exists_sr_with_that_id = await sub_request.get_last_exists_sr_with_that_id(exist_srs_with_that_id)

    new_number_of_sr = last_exists_sr_with_that_id + 1

    match await sub_request.insert_new_sub_request(new_number_of_sr):
        case True:
            return JSONResponse(status_code=201, content={"message": "Ваша заявка успешно создана."})
        case False:
            raise bad_request_id_exception
        case _:
            raise api_exception


@router.delete("/{sub_request_id}",
               status_code=204,
               summary="Удаление sub-request")
async def remove_sub_request(sub_request_id: UUID, session: AsyncSession = SessionDep):
    api_exception = HTTPException(500,
                                  {"message":"Ошибка сервера. Повторите попытку позже."})

    sub_request = LoanSubRequestService(session=session, dao=SubRequestDAO())
    if await sub_request.remove_sub_request_by_id(sub_request_id):
        return JSONResponse(status_code=204, content={"message": "Sub-request deleted."})
    raise api_exception
