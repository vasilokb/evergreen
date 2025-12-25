import uuid
from datetime import datetime, date
from decimal import Decimal

from sqlalchemy import (
    DateTime,
    ForeignKey,
    Integer,
    String,
    CheckConstraint,
    UniqueConstraint,
    Index,
    func,
    BigInteger,
    DECIMAL,
    SmallInteger,
    Text,
    Date,
    Enum
)
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column, relationship
from app.dao.database import Base
from app.enums import AffiliationTypeEnum, LoanRequestFormOwnershipEnum, StatusNameEnum, StatusDescriptionEnum, \
    AffiliatedLoadRelationTypeEnum

CASCADE = "all, delete-orphan"  # добавить к связям


class Pledge(Base):
    __tablename__ = "pledges"
    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    name: Mapped[str] = mapped_column(String(100), nullable=False)
    description: Mapped[str] = mapped_column(String(100), nullable=False)

    loan_request: Mapped[list['LoanRequest']] = relationship("LoanRequest",
                                                             back_populates="pledge")


class SubRequest(Base):
    __tablename__ = "sub_request"

    id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    sub_request_id: Mapped[str] = mapped_column(String(50), nullable=False,default='0')
    request_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("loan_request.request_id"), nullable=False)
    take_amount: Mapped[Decimal] = mapped_column(DECIMAL(15, 2), nullable=False)
    create_date: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now(), nullable=False)
    status_update_date: Mapped[datetime] = mapped_column(DateTime(timezone=True), onupdate=func.now(),
                                                         server_default=func.now(), nullable=False)
    close_date: Mapped[datetime] = mapped_column(DateTime(timezone=True,),nullable=True)
    sub_request_status: Mapped[str] = mapped_column(String(255), nullable=False)
    comment: Mapped[str] = mapped_column(String(255), nullable=False)

    request: Mapped['LoanRequest'] = relationship("LoanRequest",
                                                  uselist=False,
                                                  back_populates="sub_requests",
                                                  )


class DocumentTemplates(Base):
    __tablename__ = "document_templates"

    id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    code: Mapped[str] = mapped_column(Text, nullable=False, unique=True)
    name: Mapped[str] = mapped_column(Text, nullable=False)
    content: Mapped[str] = mapped_column(Text, nullable=False)
    createdAt: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now(), nullable=False)
    updatedAt: Mapped[datetime] = mapped_column(DateTime(timezone=True), onupdate=func.now(),
                                                server_default=func.now(), nullable=False)


class Purpose(Base):
    __tablename__ = "purpose"
    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True, nullable=False)
    name: Mapped[str] = mapped_column(String(100), nullable=False)
    description: Mapped[str] = mapped_column(String(100), nullable=False)

    loan_request: Mapped[list['LoanRequest']] = relationship("LoanRequest",
                                                             back_populates="purpose")


class Status(Base):
    __tablename__ = "status"
    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True, nullable=False)

    name: Mapped[Enum] = mapped_column(Enum(StatusNameEnum, create_constraint=True), nullable=False)
    description: Mapped[Enum] = mapped_column(Enum(StatusDescriptionEnum,
                                                   values_callable=lambda x: [e.value for e in x],
                                                   create_constraint=True),
                                              nullable=False)

    loan_request: Mapped[list['LoanRequest']] = relationship("LoanRequest",
                                                             back_populates="status",
                                                             uselist=True)

    request_status_saga_recovery: Mapped[list['RequestStatusSagaRecovery']] = relationship("RequestStatusSagaRecovery",
                                                                                           back_populates="previous_status",
                                                                                           uselist=True)


class RequestStatusSagaRecovery(Base):
    __tablename__ = "request_status_saga_recovery"

    id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    saga_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True))
    request_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("loan_request.request_id"), nullable=False)
    previous_status_id: Mapped[int] = mapped_column(Integer, ForeignKey("status.id"), nullable=False)

    previous_status: Mapped['Status'] = relationship('Status',
                                                     back_populates="request_status_saga_recovery",
                                                     uselist=False,
                                                     )

    request: Mapped['LoanRequest'] = relationship("LoanRequest",
                                                  back_populates="request_status_saga_recovery",
                                                  uselist=False,
                                                  )

    __table_args__ = (
        UniqueConstraint('saga_id', 'request_id'),
    )


class AffiliatedLoadMVP2(Base):
    __tablename__ = "affiliated_load_mvp2"
    affiliated_entity_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("affiliated_entity_mvp2.id"),
                                                       primary_key=True)
    loan_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("loan_request.request_id"), nullable=False)
    relationship_type: Mapped[Enum] = mapped_column(Enum(AffiliatedLoadRelationTypeEnum,
                                                         create_constraint=True,
                                                         values_callable=lambda x: [e.value for e in x]),
                                                    nullable=False)

    loan: Mapped['LoanRequest'] = relationship("LoanRequest",
                                               back_populates="affiliated_load")

    affiliated_entity: Mapped['AffiliatedEntityMVP2'] = relationship("AffiliatedEntityMVP2",
                                                                     back_populates="affiliated_load")
    __table_args__ = (
        Index("idx_affiliated_load_mvp2_affiliated_entity_id", "affiliated_entity_id"),
    )


class AffiliatedEntityMVP2(Base):
    __tablename__ = "affiliated_entity_mvp2"
    id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    last_name: Mapped[str] = mapped_column(String(100), nullable=False)
    first_name: Mapped[str] = mapped_column(String(100), nullable=False)
    patronymic_name: Mapped[str] = mapped_column(String(100), nullable=True)
    passport_number: Mapped[str] = mapped_column(String(20), nullable=False)
    birth_date: Mapped[date] = mapped_column(Date, nullable=False)
    affiliation_type: Mapped[Enum] = mapped_column(Enum(AffiliationTypeEnum,
                                                        create_constraint=True,
                                                        ), nullable=False)
    share_percentage: Mapped[Decimal] = mapped_column(DECIMAL(5, 2), nullable=False)

    client_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True),
                                            ForeignKey("loan_request.client_id", ondelete='SET NULL'),
                                            nullable=True, )  # в документации foreignkey неясно куда

    affiliated_load: Mapped[list['AffiliatedLoadMVP2']] = relationship("AffiliatedLoadMVP2",
                                                                       back_populates="affiliated_entity")

    client: Mapped['LoanRequest'] = relationship('LoanRequest',
                                                 uselist=False,
                                                 back_populates="affiliated_entity")
    __table_args__ = (
        CheckConstraint(
            "share_percentage >= 0 AND share_percentage <= 100",
            name="check_share_percentage"),
        Index("idx_affiliated_entity_mvp2_id", "id")
    )


class LoanRequest(Base):
    __tablename__ = "loan_request"

    request_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    main_request_id: Mapped[int] = mapped_column(BigInteger, nullable=False)
    create_date: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now(), nullable=False)
    amount: Mapped[Decimal] = mapped_column(DECIMAL(15, 2), nullable=False)
    term_months: Mapped[int] = mapped_column(SmallInteger, nullable=False)
    purpose_id: Mapped[int] = mapped_column(Integer, ForeignKey("purpose.id"), nullable=False)
    manager_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), nullable=False)
    close_date: Mapped[datetime] = mapped_column(DateTime(timezone=True), nullable=True)
    status_id: Mapped[int] = mapped_column(Integer, ForeignKey("status.id"), nullable=False, default=1)
    pledge_id: Mapped[int] = mapped_column(Integer, ForeignKey("pledges.id"), nullable=False)
    comment: Mapped[str] = mapped_column(String(255), nullable=False)

    client_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), nullable=False,
                                            unique=True)  # в документации foreignkey неясно куда

    name_client: Mapped[str] = mapped_column(String(255), nullable=False)
    form_ownership: Mapped[Enum] = mapped_column(Enum(LoanRequestFormOwnershipEnum,
                                                      length=150,
                                                      native_enum=False,
                                                      create_constraint=True,
                                                      values_callable=lambda x: [e.value for e in x]), nullable=False)

    inn_client: Mapped[str] = mapped_column(String(12), nullable=False)
    ogrn_client: Mapped[str] = mapped_column(String(15), nullable=False)
    okved_client: Mapped[str] = mapped_column(String(255), nullable=False)
    cur_account_id: Mapped[UUID] = mapped_column(UUID(as_uuid=True), nullable=False)

    request_status_saga_recovery: Mapped[list['RequestStatusSagaRecovery']] = (
        relationship("RequestStatusSagaRecovery",
                     cascade=CASCADE,
                     back_populates="request",
                     uselist=True))

    affiliated_load: Mapped[list['AffiliatedLoadMVP2']] = relationship("AffiliatedLoadMVP2",
                                                                       back_populates="loan")

    affiliated_entity: Mapped[list['AffiliatedEntityMVP2']] = relationship("AffiliatedEntityMVP2",
                                                                           uselist=True,
                                                                           back_populates="client")

    status: Mapped['Status'] = relationship('Status',
                                            back_populates="loan_request",
                                            uselist=False,
                                            )

    purpose: Mapped['Purpose'] = relationship("Purpose",
                                              back_populates="loan_request",
                                              uselist=False,
                                              )

    pledge: Mapped['Pledge'] = relationship("Pledge",
                                            back_populates="loan_request",
                                            uselist=False,
                                            )

    sub_requests: Mapped[list['SubRequest']] = relationship("SubRequest",
                                                            uselist=True,
                                                            back_populates="request")

    __table_args__ = (
        Index("idx_loan_request_request_id", "request_id"),
    )
