import uuid

import pydantic
from fastapi import APIRouter, HTTPException, Response
from sqlalchemy.ext.asyncio import AsyncSession

from sqlalchemy.exc import SQLAlchemyError
from app.dao.clients import LoanRequestDAO
from app.dao.session_maker import SessionDep
from app.loan_request.schemas import LoanRequestResponse
from app.loan_request.services.receiving_information import search_request_by_request_id_or_none

router = APIRouter(prefix="/search")


@router.get("/{loan_request_id}",
            status_code=200,
            response_model=LoanRequestResponse,
            summary="ep 4.8 get info about loan request"
            )
async def get_loan_request(loan_request_id: uuid.UUID, session: AsyncSession = SessionDep):
    exception = HTTPException(status_code=404, detail="Loan request not found")
    try:
        loan_request = await search_request_by_request_id_or_none(loan_request_id,
                                                                  session,
                                                                  LoanRequestDAO())

        if loan_request:
            return loan_request

        raise exception
    except (pydantic.ValidationError, SQLAlchemyError):
        return Response(status_code=500, media_type="application/json", content={
            "message": "Ошибка сервера. Повторите попытку позже"
        })
