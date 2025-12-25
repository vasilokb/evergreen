from decimal import Decimal


class TurnoverService:
    @staticmethod
    def calculate_turnover(revenue: Decimal, average_value: Decimal) -> Decimal:
        return (revenue / average_value).quantize(Decimal("0.01"))
