import logging

from fastapi import APIRouter, Path, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession

from app.dao.client import ClientDAO, CreditHistoryDAO
from app.dao.session_maker import TransactionSessionDep
from app.scoring.schemas import (
    INNFilter,
    ClientFilter,
    CreditHistoryCreate,
    CreditHistoryResponse,
)
from app.scoring.services.bki_service import BKIService

router = APIRouter()


@router.get(
    "/v1.0/bki/{inn}",
    summary="Получение финансовых данных клиента из БКИ",
    response_model=CreditHistoryResponse,
)
async def get_credit_history(
    inn: str = Path(..., description="ИНН клиента"),
    session: AsyncSession = TransactionSessionDep,
):
    client = await ClientDAO.find_one_or_none(session, INNFilter(inn=inn))
    if not client:
        raise HTTPException(status_code=404, detail="Клиент с таким ИНН не найден")

    credit_history = await CreditHistoryDAO.find_one_or_none(
        session, ClientFilter(client_id=client.id)
    )
    if not credit_history:
        ch_data = CreditHistoryCreate(client_id=client.id)
        credit_history = await CreditHistoryDAO.add(session, ch_data)
        await session.commit()

    try:
        bki_data = await BKIService.get_credit_history(inn)
        return CreditHistoryResponse(**bki_data, credit_id=credit_history.id)
    except Exception as e:
        logging.error(f"Ошибка при получении финансовых данных клиента из БКИ: {e}")
        raise HTTPException(status_code=500, detail="Отсутствие соединения с сервером")
