import logging

from fastapi import APIRouter, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from app.dao.client import FinancialReportDAO
from app.dao.session_maker import TransactionSessionDep
from app.scoring.schemas import (
    ProfitabilityRequest,
    ProfitabilityResponse,
    FinancialReportFilter,
    FinancialReportUpdate
)

router = APIRouter()


@router.post(
    "/api/scoring/v1.0/calculate-profitability",
    response_model=ProfitabilityResponse,
)
async def calculate_profitability(
        profitability: ProfitabilityRequest,
        session: AsyncSession = TransactionSessionDep
):
    try:
        profitability_amount = profitability.profit / profitability.average_value

        financial_report = await FinancialReportDAO.find_one_or_none(
            session,
            FinancialReportFilter(client_id=profitability.id)
        )

        if not financial_report:
            logging.info("Клиент не найден")
            raise HTTPException(status_code=404, detail="Client not found")

        filters = FinancialReportFilter(client_id=profitability.id)
        values = FinancialReportUpdate(profitability=profitability_amount)
        await FinancialReportDAO.update(session=session, filters=filters, values=values)
        await session.commit()

    except Exception as e:
        logging.error(f"Internal Server Error: {e}")
        raise HTTPException(status_code=500, detail="Internal Server Error")

    return ProfitabilityResponse(
        profitability=profitability_amount
    )
