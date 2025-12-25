import logging

from fastapi import APIRouter, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession

from app.dao.client import ClientDAO, FinancialReportDAO, FinancialReportDateDAO
from app.dao.session_maker import TransactionSessionDep
from app.scoring.schemas import (
    TurnoverResponse,
    TurnoverRequest,
    ClientFilter,
    Turnover,
    FinancialReportIdFilter,
)
from app.scoring.services.turnover_service import TurnoverService

router = APIRouter()


@router.post(
    "/calculate-turnover",
    summary="Расчет коэффициента оборачиваемости активов",
    response_model=TurnoverResponse,
)
async def calculate_turnover(
    data: TurnoverRequest, session: AsyncSession = TransactionSessionDep
):
    client = await ClientDAO.find_one_or_none_by_id(data.client_id, session)

    if not client:
        raise HTTPException(status_code=404, detail="Клиент не найден")

    turnover = TurnoverService.calculate_turnover(data.revenue, data.average_value)

    try:
        financial_report = await FinancialReportDAO.find_one_or_none(
            session, ClientFilter(client_id=client.id)
        )
        await FinancialReportDAO.update(
            session, ClientFilter(client_id=client.id), Turnover(turnover=turnover)
        )
        await FinancialReportDateDAO.update(
            session,
            FinancialReportIdFilter(financial_reports_id=financial_report.id),
            data,
        )
        await session.commit()
    except Exception as e:
        logging.error(f"Ошибка при расчете коэффициента оборачиваемости активов: {e}")
        raise HTTPException(status_code=500, detail="Ошибка сохранения показателя")

    return TurnoverResponse(client_id=client.id, turnover=turnover)
