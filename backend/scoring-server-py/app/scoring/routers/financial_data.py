import logging

from fastapi import APIRouter, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession

from app.dao.client import FinancialReportDAO, FinancialReportDateDAO, ScoreDAO
from app.dao.session_maker import TransactionSessionDep
from app.scoring.schemas import (
    FinancialDataResponse,
    FinancialDataRequest,
    ClientFilter,
    FinancialReportIdFilter,
    ScoreFinancialReport,
    FinancialReportDateUpdate,
)
from app.scoring.services.financial_data_service import FinancialDataService

router = APIRouter()


@router.post(
    "/financial-data",
    summary="Данные финансовой отчетности",
    response_model=FinancialDataResponse,
)
async def calculate_financial_data(
    data: FinancialDataRequest, session: AsyncSession = TransactionSessionDep
):
    financial_report = await FinancialReportDAO.find_one_or_none(
        session, ClientFilter(client_id=data.client_id)
    )
    if not financial_report:
        raise HTTPException(status_code=404, detail="Данные не найдены")

    data_update = FinancialReportDateUpdate(
        profit=data.profit,
        profit_before_tax=data.profit_before_tax,
        revenue=data.revenue,
    )
    try:
        financial_score = FinancialDataService.calculate_financial_score(
            financial_report.liquidity,
            financial_report.autonomy,
            financial_report.profitability,
            financial_report.turnover,
            data.revenue,
            data.profit_before_tax,
            data.profit,
        )
        await FinancialReportDateDAO.update(
            session,
            FinancialReportIdFilter(financial_reports_id=financial_report.id),
            data_update,
        )
        await ScoreDAO.update(
            session,
            ClientFilter(client_id=data.client_id),
            ScoreFinancialReport(financial_reports=financial_score),
        )
        await session.commit()
    except Exception as e:
        logging.error(f"Ошибка при работе с данными финансовой отчетности: {e}")
        raise HTTPException(
            status_code=500, detail="Ошибка сервера. Повторите попытку позже"
        )

    return FinancialDataResponse(success=True, data=data)
