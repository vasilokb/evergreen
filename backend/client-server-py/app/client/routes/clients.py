from uuid import UUID

from fastapi import APIRouter, HTTPException
from loguru import logger
from sqlalchemy.ext.asyncio import AsyncSession

from app.client.schemas import (
    ClientActivationResponse,
    ClientActiveFilter,
    ClientCreateResponse,
    ClientInfo,
    OperationMessage,
)
from app.client.services.clients_service import ClientService
from app.dao.session_maker import TransactionSessionDep

router = APIRouter(prefix="/clients", tags=["Clients"])


@router.post("/create_client", summary="Добавление клиента", response_model=ClientCreateResponse)
async def create_client(client_data: ClientInfo, session: AsyncSession = TransactionSessionDep):
    try:
        return await ClientService.create(session, client_data)
    except Exception as e:
        logger.error(f"Неизвестная ошибка: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.patch("/create_client/{client_id}", summary="Обновление данных клиента", response_model=OperationMessage)
async def update_data_client(client_id: UUID, client_data: ClientInfo, session: AsyncSession = TransactionSessionDep):
    try:
        return await ClientService.update(session, client_id, client_data)
    except Exception as e:
        logger.error(f"Неизвестная ошибка: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.patch("/activation-status", summary="Управление статусом активности клиентов",
              response_model=ClientActivationResponse)
async def update_activation_status(data: ClientActiveFilter, session: AsyncSession = TransactionSessionDep):
    try:
        return await ClientService.update_active_status(data, session)
    except Exception as e:
        logger.error(f"Неизвестная ошибка: {str(e)}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e