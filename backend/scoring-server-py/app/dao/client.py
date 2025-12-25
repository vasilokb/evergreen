from app.dao.base import BaseDAO
from app.scoring.models import (
    Client,
    Score,
    CreditHistory,
    CreditHistoryDate,
    FinancialReport,
    FinancialReportDate,
    ScoreHistory
)


class ClientDAO(BaseDAO[Client]):
    model = Client


class CreditHistoryDAO(BaseDAO[CreditHistory]):
    model = CreditHistory


class CreditHistoryDateDAO(BaseDAO[CreditHistoryDate]):
    model = CreditHistoryDate


class ScoreDAO(BaseDAO[Score]):
    model = Score


class ScoreHistoryDAO(BaseDAO[ScoreHistory]):
    model = ScoreHistory


class FinancialReportDAO(BaseDAO[FinancialReport]):
    model = FinancialReport


class FinancialReportDateDAO(BaseDAO[FinancialReportDate]):
    model = FinancialReportDate
