from datetime import date, UTC
from decimal import Decimal
from uuid import UUID
from datetime import datetime

from pydantic import BaseModel, Field, ConfigDict, field_validator


class ClientIDBase(BaseModel):
    client_id: UUID = Field(description="Идентификатор клиента", alias="clientId")

    model_config = ConfigDict(validate_by_name=True, validate_by_alias=True)


class LoanInfo(BaseModel):
    credit_number: str = Field(description="Идентификатор кредитного договора")
    loan_term: int = Field(description="Срок кредита в месяцах", alias="loanTerm")
    real_loan_term: int = Field(
        description="Срок погашения в месяцах", alias="realLoanTerm"
    )


class EarlyRepaymentResponse(ClientIDBase):
    early_repayment_coefficient: Decimal = Field(
        description="Расчетный коэффициент досрочного погашения",
        alias="earlyRepaymentCoefficient",
    )
    loan_list: list[LoanInfo] = Field(
        description="Массив кредитных договоров клиента", alias="loanList"
    )


class LoanDealResponse(ClientIDBase):
    loan_list: list[dict] = Field(alias="loanList")

    model_config = ClientIDBase.model_config | ConfigDict(extra="ignore")


class CreditHistoryDateCreate(BaseModel):
    credit_history_id: UUID = Field(description="id записи из таблицы credit_history")
    credit_number: str = Field(description="Идентификатор кредитного договора")
    loan_term: int = Field(description="Срок кредита")
    real_loan_term: int = Field(description="Фактический срок погашения")
    overdue_amount: Decimal | None = Field(
        None, description="Сумма просроченных платежей"
    )
    total_debt: Decimal | None = Field(None, description="Общая сумма задолженности")


class CreditHistoryFilter(BaseModel):
    id: UUID


class ClientFilter(ClientIDBase):
    pass


class INNFilter(BaseModel):
    inn: str


class CreditHistoryUpdate(BaseModel):
    early_repayment: Decimal = Field(description="Коэффициент досрочного погашения")


class ProfitabilityRequest(BaseModel):
    id: UUID = Field(description="Идентификатор клиента")
    profit: Decimal = Field(description="Чистая прибыль")
    average_value: Decimal = Field(description="Среднегодовая стоимость активов", gt=0)


class ProfitabilityResponse(BaseModel):
    profitability: Decimal = Field(description="Коэффициент рентабельности активов")


class FinancialReportFilter(BaseModel):
    client_id: UUID


class FinancialReportUpdate(ProfitabilityResponse):
    profitability: Decimal


class ScoreHistoryResponse(BaseModel):
    clientId: UUID = Field(description="Уникальный идентификатор клиента (UUID)")
    scoreDate: datetime = Field(description="Дата расчета скор-рейтинга (ГГГГ-ММ-ДД)")
    scorePoint: Decimal = Field(description="Рассчитанное значение скор-рейтинга")


class ScoreHistoryFilter(BaseModel):
    clientId: UUID = Field(description="Уникальный идентификатор клиента (UUID)")


class CreditHistoryCreate(BaseModel):
    client_id: UUID
    total_loans: int | None = None
    early_repayment: Decimal | None = None
    overdue_debt: Decimal | None = None


class CreditHistoryResponse(BaseModel):
    credit_id: str = Field(description="Идентификатор кредита")
    amount: int = Field(description="Сумма кредита")
    balance_amount: int = Field(description="Сумма остатка кредита")
    overdue: int = Field(description="Сумма просроченного платежа")
    status: str = Field(description="Статус кредита")
    issued_date: date = Field(description="Дата выдачи кредита")

    model_config = ConfigDict(extra="ignore")


class ScorePointsResponse(ClientIDBase):
    scorePoint: Decimal = Field(description="Рассчитанный скоррейтинг")


class TurnoverRequest(ClientIDBase):
    revenue: Decimal = Field(description="Выручка клиента за период")
    average_value: Decimal = Field(
        description="Среднегодовая стоимость активов клиента"
    )

    @field_validator("revenue", "average_value")
    @classmethod
    def check_positive(cls, value: Decimal) -> Decimal:
        if value <= 0:
            raise ValueError("Данные введены некорректно, повторите ввод")
        return value


class Turnover(BaseModel):
    turnover: Decimal = Field(description="Коэффициент оборачиваемости активов")


class TurnoverResponse(ClientIDBase, Turnover):
    pass


class FinancialReportIdFilter(BaseModel):
    financial_reports_id: UUID


class FinancialDataBase(BaseModel):
    revenue: Decimal = Field(description="Выручка", gt=0)
    profit_before_tax: Decimal = Field(description="Прибыль до налогообложения", gt=0)
    profit: Decimal = Field(description="Чистая прибыль", gt=0)


class FinancialDataRequest(ClientIDBase, FinancialDataBase):
    pass


class FinancialDataResponse(BaseModel):
    success: bool = Field(description="Статус успешности операции")
    data: FinancialDataRequest = Field(description="Финансовые данные клиента")
    timestamp: datetime = Field(
        description="Метка времени ответа", default_factory=lambda: datetime.now(UTC)
    )


class ScoreFinancialReport(BaseModel):
    financial_reports: Decimal


class FinancialReportDateUpdate(FinancialDataBase):
    pass


class ScoringPoint(BaseModel):
    score_point: int = Field(description="Показатель скор-рейтинга", alias="scorePoint")

    model_config = ConfigDict(validate_by_name=True, validate_by_alias=True)


class ScoringResponse(ClientIDBase, ScoringPoint):
    date: datetime = Field(
        description="Текущая дата", default_factory=lambda: datetime.now(UTC)
    )
    message: str = Field(description="Сообщение об успешном расчете")


class ScoringHistory(ClientIDBase, ScoringPoint):
    date: datetime = Field(default_factory=lambda: datetime.now(UTC))
