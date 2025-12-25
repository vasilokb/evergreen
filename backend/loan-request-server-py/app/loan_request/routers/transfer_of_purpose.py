from fastapi import APIRouter, HTTPException, Response
from sqlalchemy.ext.asyncio import AsyncSession

from app.dao.clients import PurposeDAO
from app.dao.session_maker import SessionDep
from app.loan_request.schemas import PurposeResponse
from app.loan_request.services.transfer_of_purpose_service import get_purpose_list_or_none

API_EXCEPTION = HTTPException(500,
                              {"message": "Ошибка сервера. Повторите попытку позже."})

router = APIRouter(prefix="/purposes")


@router.get("/", response_model=list[PurposeResponse])
async def get_purposes(session: AsyncSession = SessionDep):
    purposes = await get_purpose_list_or_none(session, PurposeDAO())
    if purposes:
        return purposes
    raise API_EXCEPTION
