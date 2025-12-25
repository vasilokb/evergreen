from decimal import Decimal


class FinancialDataService:
    @staticmethod
    def calculate_financial_score(
        liquidity: Decimal,
        autonomy: Decimal,
        profitability_assets: Decimal,
        turnover_assets: Decimal,
        revenue: Decimal,
        profit_before_tax: Decimal,
        profit: Decimal,
    ) -> Decimal:
        result = (
            Decimal("0.15") * liquidity
            + Decimal("0.2") * autonomy
            + Decimal("0.1") * profitability_assets
            + Decimal("0.15") * turnover_assets
            + Decimal("0.1") * (revenue + 1).ln()
            + Decimal("0.1") * (profit_before_tax + 1).ln()
            + Decimal("0.15") * (profit + 1).ln()
        )

        return result.quantize(Decimal("0.0001"))
