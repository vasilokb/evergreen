from loguru import logger
from pydantic import BaseModel
from sqlalchemy import func
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select

from app.client.models import (
    BusinessVolume,
    Client,
    ClientRepresentative,
    FormOwnership,
    Okved,
    TelNumber,
)
from app.dao.base import BaseDAO


class ClientDAO(BaseDAO):
    model = Client

    @classmethod
    async def find_all_manager_and_count_client(cls, session: AsyncSession):
        logger.info("Поиск всех менеджеров и количества их клиентов")
        try:
            query = (
                select(
                    cls.model.manager_id, func.count(cls.model.id).label("client_count")
                )
                .where(cls.model.is_active == True)
                .group_by(cls.model.manager_id)
                .order_by(func.count(cls.model.id).desc()))
            result = await session.execute(query)
            records = result.all()
            logger.info(f"Найдено {len(records)} менеджеров с клиентами.")
            return [
                {
                    "manager_id": str(manager_id),
                    "client_count": client_count
                }
                for manager_id, client_count in records
            ]
        except SQLAlchemyError as e:
            logger.error(f"Ошибка при поиске всех менеджеров: {e}")
            raise

    @classmethod
    async def find_all(cls, session: AsyncSession, filters: BaseModel | None, order_by=None, limit: int | None = None,
                       offset: int | None = None, ):
        if filters:
            filter_dict = {
                k: v for k, v in filters.model_dump(exclude_unset=True).items() if v is not None
            }
        else:
            filter_dict = {}
        logger.info(f"Поиск всех записей {cls.model.__name__} по фильтрам: {filter_dict}")
        try:

            query = select(cls.model).filter_by(**filter_dict)
            if order_by is not None:
                query = query.order_by(order_by)
            if limit is not None:
                query = query.limit(limit)
            if offset is not None:
                query = query.offset(offset)
            result = await session.execute(query)
            records = result.scalars().unique().all()
            logger.info(f"Найдено {len(records)} записей.")
            return records
        except SQLAlchemyError as e:
            logger.error(f"Ошибка при поиске всех записей по фильтрам {filter_dict}: {e}")
            raise


class TelNumberDAO(BaseDAO):
    model = TelNumber


class ClientRepresentativeDAO(BaseDAO):
    model = ClientRepresentative


class FormOwnershipDAO(BaseDAO):
    model = FormOwnership


class OkvedDAO(BaseDAO):
    model = Okved


class BusinessVolumeDAO(BaseDAO):
    model = BusinessVolume
