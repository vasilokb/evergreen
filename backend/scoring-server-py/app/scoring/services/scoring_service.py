from decimal import Decimal, ROUND_HALF_UP


class ScoringService:
    @staticmethod
    def calculate_score(
        account_history: Decimal,
        credit_history: Decimal,
        financial_reports: Decimal,
        cb_history: Decimal,
    ) -> Decimal:
        """Расчет скор-рейтинга"""
        score_point = (
            Decimal("0.3") * account_history
            + Decimal("0.25") * credit_history
            + Decimal("0.15") * financial_reports
            + Decimal("0.05") * cb_history
        )
        score_point = score_point.quantize(Decimal("1"), rounding=ROUND_HALF_UP)

        return score_point
