from decimal import Decimal
from uuid import UUID

from app.scoring.schemas import CreditHistoryDateCreate


class EarlyRepaymentCalculator:
    @staticmethod
    def calculate(
        loan_list: list[dict], credit_history_id: UUID
    ) -> tuple[Decimal, list[CreditHistoryDateCreate]]:
        coefficient = Decimal("0.0")
        credit_history_date_list: list[CreditHistoryDateCreate] = []

        for loan in loan_list:
            if loan.get("realloanterm"):
                coefficient += Decimal(loan["loanterm"]) / Decimal(loan["realloanterm"])
            credit_history_date_list.append(
                CreditHistoryDateCreate(**loan, credit_history_id=credit_history_id)
            )

        return coefficient, credit_history_date_list
