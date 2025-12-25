from uuid import UUID

import httpx
from fastapi import HTTPException

from app.config import settings
from app.scoring.schemas import LoanDealResponse


class LoanDealService:
    BASE_URL = settings.LOAN_DEAL_SERVICE_URL

    @classmethod
    async def get_early_repayment(cls, client_id: UUID) -> LoanDealResponse:
        async with httpx.AsyncClient() as client:
            response = await client.get(
                f"{cls.BASE_URL}/credit-history/earlyRepayment/{client_id}"
            )
        if response.status_code != 200:
            raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера")

        loan_deal_response = LoanDealResponse(**response.json())
        return loan_deal_response
