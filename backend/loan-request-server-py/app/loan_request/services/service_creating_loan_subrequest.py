from uuid import UUID
from venv import logger
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.exc import SQLAlchemyError, DBAPIError
from app.dao.base import BaseDAO
from app.loan_request.schemas import SubrequestReq, generate_trivial_schema
from loguru import logger


class LoanSubRequestService:

    def __init__(self, *, session: AsyncSession, dao: BaseDAO, request: SubrequestReq | None = None):
        self._session = session
        self._dao = dao
        self._request = request

    @staticmethod
    async def get_last_exists_sr_with_that_id(exist_srs_with_that_id: list) -> int:

        match len(exist_srs_with_that_id):
            case 0:
                last_exists_sr_with_that_id = -1
            case x:
                last_exists_sr_with_that_id = x

        return last_exists_sr_with_that_id

    async def insert_new_sub_request(self, new_number: int) -> bool | None:
        try:
            db_sr = self._request
            if new_number:
                db_sr.sub_request_id = db_sr.sub_request_id + f"_{new_number}"
            db_sr.sub_request_status = 'DRAFT'  # в тз не указано, что тут ставить
            await self._dao.add(session=self._session, values=db_sr)
            await self._session.commit()

            return True

        except DBAPIError:  # Ошибка при добавлении в базу данных (ловля несуществующего lone request)
            await self._session.rollback()
            return False


        except SQLAlchemyError:
            await self._session.rollback()
            logger.error("Ошибка добавления sub request")
            return

    async def remove_sub_request_by_id(self, sub_request_id: str | UUID) -> bool | None:
        try:
            filter = generate_trivial_schema(['id', str])(id=sub_request_id)
            await self._dao.delete(session=self._session, filters=filter)
            await self._session.commit()
            return True

        except SQLAlchemyError:
            await self._session.rollback()
            logger.error("Ошибка удаления sub request")
            return

    async def get_all_sub_requests_by_sub_request_id_or_none(self) -> list | None:

        try:
            list_of_sr_with_same_id = await self._dao.find_all_by_like_option_or_none(session=self._session,
                                                                                      filters={
                                                                                          "sub_request_id": self._request.sub_request_id})
            return list_of_sr_with_same_id

        except SQLAlchemyError:
            await self._session.rollback()
            logger.error("Ошибка поиска sub requests")
            return

    def __repr__(self):
        return f"dao: {self._dao.__class__.__name__} ; session:{self._session}"
