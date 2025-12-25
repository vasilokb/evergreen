import uuid
import pydantic

from sqlalchemy.ext.asyncio import AsyncSession
from app.dao.base import BaseDAO
from app.loan_request.models import LoanRequest
from app.loan_request.schemas import LoanRequestDAORequest


async def search_request_by_request_id_or_none(loan_request_id: uuid.UUID,
                                               session: AsyncSession,
                                               dao: BaseDAO, ) -> LoanRequest | None:
    try:
        dao_request = LoanRequestDAORequest(request_id=loan_request_id)
        loan_request = await dao.find_one_or_none(session=session,
                                                  filters=dao_request)
        if loan_request is not None:
            await loan_request.awaitable_attrs.purpose
            await loan_request.awaitable_attrs.pledge
            return loan_request
        return

    except (pydantic.ValidationError, ValueError):
        return
