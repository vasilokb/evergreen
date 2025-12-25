from typing import List

from sqlalchemy.ext.asyncio import AsyncSession
from app.dao.base import BaseDAO
from sqlalchemy.exc import SQLAlchemyError
from loguru import logger

from app.loan_request.models import Purpose


async def get_purpose_list_or_none(session: AsyncSession, dao: BaseDAO) -> List[Purpose] | None:
    try:
        return await dao.find_all(session, filters=None)
    except SQLAlchemyError:
        logger.exception("Error occurred while retrieving purpose list")
        return None
