import uuid
from enum import Enum
from sqlalchemy.exc import SQLAlchemyError
from loguru import logger

from app.dao.base import BaseDAO
from sqlalchemy.ext.asyncio import AsyncSession
from app.loan_request.models import LoanRequest, Status
from app.loan_request.schemas import generate_trivial_schema
from app.loan_request.services.request_sender import RequestSender


class LoanRequestService:
    def __init__(self, param: uuid.UUID | None,
                 body: dict | None,
                 *,
                 session: AsyncSession | None = None,
                 dao: BaseDAO | None = None,
                 ):
        if dao:
            self._dao = dao
        if session:
            self._session = session
        self._path = param
        self._body = body
        self._sender = None

    def set_sender(self, sender: RequestSender):
        if not isinstance(sender, RequestSender):
            raise TypeError("Must be a RequestSender object")
        self._sender = sender

    async def send_request_to_orchestrator(self):
        async with self._sender:
            return await self._sender.get_response_or_none()

    async def get_loan_request_or_none(self) -> LoanRequest | None:

        data = {"request_id": self._path, }
        filter = generate_trivial_schema(data)(**data)

        try:
            return await self._dao.find_one_or_none(self._session, filter)

        except SQLAlchemyError:
            logger.exception("Error while searching loan request")
            return

    @staticmethod
    async def get_status_of_loan_request_or_none(lr: LoanRequest) -> Status | None:
        try:
            return await lr.awaitable_attrs.status
        except AttributeError:
            return

    async def get_status_by_name_or_none(self, status_dao: BaseDAO, enum_name: Enum) -> Status | None:
        data = {"name": enum_name}
        filter = generate_trivial_schema(data)(**data)

        try:
            status_list = await status_dao.find_all(self._session, filter)
            return list(status_list)[-1] if len(status_list) > 0 else None

        except SQLAlchemyError:
            logger.exception("status with the required name not found")
            return

    async def set_new_status_or_none(self, loan_request: LoanRequest, status: Status) -> bool | None:
        try:
            loan_request.status_id = status.id
            loan_request.status = status
            return True

        except SQLAlchemyError:
            logger.exception("update status problem")
            return

    def __repr__(self):
        return f"{self.__class__.__name__} with dao : {self._dao} body : {self._body} path : {self._path}"
