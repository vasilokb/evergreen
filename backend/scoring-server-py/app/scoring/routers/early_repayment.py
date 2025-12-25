import logging
from uuid import UUID

from fastapi import APIRouter, HTTPException, Path
from sqlalchemy.ext.asyncio import AsyncSession
from app.dao.client import CreditHistoryDAO, CreditHistoryDateDAO
from app.dao.session_maker import TransactionSessionDep
from app.scoring.schemas import (
    EarlyRepaymentResponse,
    CreditHistoryFilter,
    CreditHistoryUpdate,
    ClientFilter,
)
from app.scoring.services.early_repayment_service import EarlyRepaymentCalculator
from app.scoring.services.loan_deal_service import LoanDealService

router = APIRouter()


@router.get(
    "/credit-history/earlyRepayment/{clientId}",
    summary="Коэффициент досрочного погашения",
    response_model=EarlyRepaymentResponse,
)
async def calculate_early_repayment_coefficient(
    client_id: UUID = Path(..., description="Идентификатор клиента"),
    session: AsyncSession = TransactionSessionDep,
):
    credit_history = await CreditHistoryDAO.find_one_or_none(
        session, ClientFilter(client_id=client_id)
    )

    if not credit_history:
        raise HTTPException(status_code=404, detail="Клиент не найден")

    try:
        loan_deal_data = await LoanDealService.get_early_repayment(client_id)
        loan_list = loan_deal_data.loan_list

        if not loan_list:
            raise HTTPException(
                status_code=500, detail="Ошибка при расчете коэффициента"
            )

        coefficient, credit_history_date_list = EarlyRepaymentCalculator.calculate(
            loan_list=loan_list, credit_history_id=credit_history.id
        )

        await CreditHistoryDateDAO.add_many(session, credit_history_date_list)

        filters = CreditHistoryFilter(id=credit_history.id)
        values = CreditHistoryUpdate(early_repayment=coefficient)
        await CreditHistoryDAO.update(session=session, filters=filters, values=values)
        await session.commit()

    except Exception as e:
        logging.error(f"Ошибка при расчете коэффициента досрочного погашения: {e}")
        raise HTTPException(status_code=500, detail="Ошибка при расчете коэффициента")

    return EarlyRepaymentResponse(
        client_id=client_id,
        loanList=loan_list,
        earlyRepaymentCoefficient=coefficient,
    )
