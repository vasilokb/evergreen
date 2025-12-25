from uuid import UUID
from sqlalchemy.ext.asyncio import AsyncSession
from fastapi import HTTPException
from app.enums import StatusEnum
from app.auth.schemas import AccountFilter, StatusFilter
from app.dao.base import BaseDAO
from sqlalchemy.exc import SQLAlchemyError
from loguru import logger


async def change_status(client_id: UUID | str,
                        status: StatusEnum,
                        exc: HTTPException,
                        dao: BaseDAO,
                        session: AsyncSession = None
                        ) -> str | None:
    """Change status of client's status."""

    try:
        result = await dao.update(session, AccountFilter(id=client_id), StatusFilter(status=status.value))
        if not result:
            raise exc
        await session.commit()
        return result
    except SQLAlchemyError:
        logger.error("Ошибка алхимии при поиске")
        raise exc


