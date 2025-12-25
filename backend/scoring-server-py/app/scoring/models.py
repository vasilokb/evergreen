import uuid
from datetime import date, datetime
from decimal import Decimal
from typing import List

from sqlalchemy import (
    Boolean,
    Date,
    DateTime,
    ForeignKey,
    Integer,
    Numeric,
    String,
    CheckConstraint,
    Index,
)
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column, relationship


class Base(DeclarativeBase):
    """Базовый класс для всех моделей"""

    pass


class Client(Base):
    """Модель клиента"""

    __tablename__ = "client"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    inn: Mapped[str] = mapped_column(String(12), unique=True, nullable=False)
    ogrn: Mapped[str] = mapped_column(String(15), unique=True, nullable=False)
    address_legal: Mapped[str] = mapped_column(String(255), nullable=False)
    start_date: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    updated_at: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    end_date: Mapped[datetime | None] = mapped_column(DateTime, nullable=True)
    is_active: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    scores: Mapped[List["Score"]] = relationship("Score", back_populates="client")
    account_histories: Mapped[List["AccountHistory"]] = relationship(
        "AccountHistory", back_populates="client"
    )
    credit_histories: Mapped[List["CreditHistory"]] = relationship(
        "CreditHistory", back_populates="client"
    )
    financial_reports: Mapped[List["FinancialReport"]] = relationship(
        "FinancialReport", back_populates="client"
    )
    cb_histories: Mapped[List["CbHistory"]] = relationship(
        "CbHistory", back_populates="client"
    )

    # Ограничения
    __table_args__ = (
        CheckConstraint("LENGTH(inn) IN (10, 12)", name="ch_client_inn"),
        CheckConstraint("LENGTH(ogrn) IN (13, 15)", name="ch_client_ogrn"),
        Index("idx_client_inn", "inn"),
        Index("idx_client_ogrn", "ogrn"),
        Index("idx_client_dates", "start_date", "end_date"),
        Index("idx_client_is_active", "is_active"),
    )


class Score(Base):
    """Модель скорингового балла"""

    __tablename__ = "score"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    client_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("client.id"), nullable=False
    )
    account_history: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    credit_history: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    financial_report: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    cb_history: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)
    score_point: Mapped[int] = mapped_column(Integer, nullable=False)
    score_date: Mapped[datetime] = mapped_column(DateTime, nullable=False)

    # Связи
    client: Mapped["Client"] = relationship("Client", back_populates="scores")


class AccountHistory(Base):
    """Модель истории счетов"""

    __tablename__ = "account_history"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    client_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("client.id"), nullable=False
    )
    opening_date: Mapped[date] = mapped_column(Date, nullable=False)
    closing_date: Mapped[date | None] = mapped_column(Date, nullable=True)
    currency: Mapped[str] = mapped_column(String(255), nullable=False)
    cur_acc_id: Mapped[str] = mapped_column(String(255), unique=True, nullable=False)
    balance_average: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    cash_flow_ratio: Mapped[Decimal | None] = mapped_column(
        Numeric(5, 4), nullable=True
    )
    turnover_average: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )

    # Связи
    client: Mapped["Client"] = relationship(
        "Client", back_populates="account_histories"
    )
    account_dates: Mapped[List["AccountDate"]] = relationship(
        "AccountDate", back_populates="account_history"
    )


class AccountDate(Base):
    """Модель данных по счету за дату"""

    __tablename__ = "account_date"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    account_history_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("account_history.id"), nullable=False
    )
    balance_end_day: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    incoming_amount: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    expense_amount: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    count_day_receipt: Mapped[int | None] = mapped_column(Integer, nullable=True)

    # Связи
    account_history: Mapped["AccountHistory"] = relationship(
        "AccountHistory", back_populates="account_dates"
    )


class CreditHistory(Base):
    """Модель кредитной истории"""

    __tablename__ = "credit_history"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    client_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("client.id"), nullable=False
    )
    total_loans: Mapped[int | None] = mapped_column(Integer, nullable=True)
    early_repayment: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    overdue_debt: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)

    # Связи
    client: Mapped["Client"] = relationship("Client", back_populates="credit_histories")
    credit_history_dates: Mapped[List["CreditHistoryDate"]] = relationship(
        "CreditHistoryDate", back_populates="credit_history"
    )


class CreditHistoryDate(Base):
    """Модель данных кредитной истории за дату"""

    __tablename__ = "credit_history_date"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    credit_history_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("credit_history.id"), nullable=False
    )
    loan_term: Mapped[int | None] = mapped_column(Integer, nullable=True)
    real_loan_term: Mapped[int | None] = mapped_column(Integer, nullable=True)
    overdue_amount: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    total_debt: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)

    # Связи
    credit_history: Mapped["CreditHistory"] = relationship(
        "CreditHistory", back_populates="credit_history_dates"
    )


class FinancialReport(Base):
    """Модель финансового отчета"""

    __tablename__ = "financial_report"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    client_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("client.id"), nullable=False
    )
    liquidity: Mapped[Decimal | None] = mapped_column(Numeric(20, 4), nullable=True)
    autonomy: Mapped[Decimal | None] = mapped_column(Numeric(20, 4), nullable=True)
    profitability: Mapped[Decimal | None] = mapped_column(Numeric(20, 4), nullable=True)
    turnover: Mapped[Decimal | None] = mapped_column(Numeric(20, 4), nullable=True)

    # Связи
    client: Mapped["Client"] = relationship(
        "Client", back_populates="financial_reports"
    )
    financial_report_dates: Mapped[List["FinancialReportDate"]] = relationship(
        "FinancialReportDate", back_populates="financial_report"
    )


class FinancialReportDate(Base):
    """Модель данных финансового отчета за дату"""

    __tablename__ = "financial_report_date"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    financial_report_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("financial_report.id"), nullable=False
    )
    current_assets: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    current_liabilities: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    equity: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)
    balance_currency: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )
    profit: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)
    average_value: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)
    revenue: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)
    profit_before_tax: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 2), nullable=True
    )

    # Связи
    financial_report: Mapped["FinancialReport"] = relationship(
        "FinancialReport", back_populates="financial_report_dates"
    )


class CbHistory(Base):
    """Модель истории кредитного бюро"""

    __tablename__ = "cb_history"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    client_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("client.id"), nullable=False
    )
    open_loans: Mapped[int | None] = mapped_column(Integer, nullable=True)
    total_debt: Mapped[Decimal | None] = mapped_column(Numeric(20, 2), nullable=True)
    overdue: Mapped[bool | None] = mapped_column(Boolean, nullable=True)
    average_loan_term_date: Mapped[date | None] = mapped_column(Date, nullable=True)
    debt_income_ratio: Mapped[Decimal | None] = mapped_column(
        Numeric(20, 4), nullable=True
    )

    # Связи
    client: Mapped["Client"] = relationship("Client", back_populates="cb_histories")


class ScoreHistory(Base):
    """Модель истории скоринговых баллов"""

    __tablename__ = "score_history"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    client_id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), ForeignKey("client.id"), nullable=False
    )
    score_point: Mapped[int] = mapped_column(Integer, nullable=False)
    score_date: Mapped[datetime] = mapped_column(DateTime, nullable=False)

    # Связи
    client: Mapped["Client"] = relationship("Client")

    # Индексы
    __table_args__ = (
        Index("idx_score_history_client_id", "client_id"),
        Index("idx_score_history_score_date", "score_date"),
    )

    def __repr__(self) -> str:
        return f"<ScoreHistory(id={self.id}, client_id={self.client_id}, score_point={self.score_point})>"
