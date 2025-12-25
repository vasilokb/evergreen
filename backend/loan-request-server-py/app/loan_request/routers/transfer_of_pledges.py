from fastapi import APIRouter, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession

from app.dao.clients import PledgeDAO
from app.dao.session_maker import SessionDep
from app.loan_request.schemas import PurposeResponse
from app.loan_request.services.transfer_of_pledges_service import get_pledges_list_or_none

API_EXCEPTION = HTTPException(500,
                              {"message": "Ошибка сервера. Повторите попытку позже."})

router = APIRouter(prefix="/pledges")


@router.get("/",
            response_model=list[PurposeResponse],
            status_code=200,
            )
async def get_pledges(session: AsyncSession = SessionDep):
    purposes = await get_pledges_list_or_none(session, PledgeDAO())
    if purposes:
        return purposes
    raise API_EXCEPTION
