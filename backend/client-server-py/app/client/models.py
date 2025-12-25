import uuid
from datetime import datetime

from sqlalchemy import (
    TIMESTAMP,
    Boolean,
    CheckConstraint,
    ForeignKey,
    Numeric,
    String,
    text,
)
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column, relationship


class Base(DeclarativeBase):
    pass


class Category(Base):
    __tablename__ = "category"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    category_name: Mapped[str] = mapped_column(String(255), nullable=False)
    description: Mapped[str] = mapped_column(String(500), nullable=False)

    clients: Mapped[list["Client"]] = relationship(back_populates="category")


class Okved(Base):
    __tablename__ = "okved"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    code: Mapped[str] = mapped_column(String(15), nullable=False)
    name: Mapped[str] = mapped_column(String(255), nullable=False)

    clients: Mapped[list["Client"]] = relationship(back_populates="okved")


class FormOwnership(Base):
    __tablename__ = "form_ownership"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    full_name: Mapped[str] = mapped_column(String(255), nullable=False)
    name: Mapped[str] = mapped_column(String(255), nullable=False)

    clients: Mapped[list["Client"]] = relationship(back_populates="form_ownership")


class ClientRepresentative(Base):
    __tablename__ = "client_representative"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    full_name: Mapped[str] = mapped_column(String(255), nullable=False)
    job_title: Mapped[str] = mapped_column(String(255), nullable=False, default="директор")
    email: Mapped[str] = mapped_column(String(255), nullable=False, unique=True)

    clients: Mapped[list["Client"]] = relationship(back_populates="representative")


class BusinessVolume(Base):
    __tablename__ = "business_volume"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    category: Mapped[str] = mapped_column(String(50), nullable=False)

    clients: Mapped[list["Client"]] = relationship(back_populates="business_volume")


class Client(Base):
    __tablename__ = "client"

    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4,
    )
    inn: Mapped[str] = mapped_column(String(12), nullable=False, unique=True)
    ogrn: Mapped[str] = mapped_column(String(15), nullable=False)

    form_ownership_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("form_ownership.id"), nullable=False
    )
    full_name_client: Mapped[str] = mapped_column(String(255), nullable=False)
    name_client: Mapped[str] = mapped_column(String(255), nullable=False)

    okved_id: Mapped[uuid.UUID] = mapped_column(ForeignKey("okved.id"), nullable=False)
    business_vol_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("business_volume.id"), nullable=False
    )
    cur_acc_id: Mapped[str | None] = mapped_column(String(20), nullable=True)

    address_legal: Mapped[str] = mapped_column(String(255), nullable=False)
    client_representative_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("client_representative.id"), nullable=False
    )

    manager_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), nullable=False)
    employee_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), nullable=False)

    revenue: Mapped[float | None] = mapped_column(Numeric, nullable=True)

    start_date: Mapped[datetime] = mapped_column(
        TIMESTAMP, server_default=text("now()"), nullable=False
    )
    updated_at: Mapped[datetime] = mapped_column(
        TIMESTAMP, server_default=text("now()"), nullable=False
    )
    end_date: Mapped[datetime | None] = mapped_column(TIMESTAMP, nullable=True)

    is_active: Mapped[bool] = mapped_column(Boolean, server_default=text("true"), nullable=False)

    category_id: Mapped[uuid.UUID] = mapped_column(ForeignKey("category.id"), nullable=False)

    __table_args__ = (
        CheckConstraint(
            "cur_acc_id >= '10000000000000000000' AND cur_acc_id <= '99999999999999999999'",
            name="client_check_cur_acc_id",
        ),
    )

    form_ownership: Mapped["FormOwnership"] = relationship(back_populates="clients")
    okved: Mapped["Okved"] = relationship(back_populates="clients")
    business_volume: Mapped["BusinessVolume"] = relationship(back_populates="clients")
    representative: Mapped["ClientRepresentative"] = relationship(back_populates="clients")
    category: Mapped["Category"] = relationship(back_populates="clients")
    phones: Mapped[list["TelNumber"]] = relationship(back_populates="client")


class TelNumber(Base):
    __tablename__ = "tel_number"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    number: Mapped[str] = mapped_column(String(15), nullable=False)
    client_id: Mapped[uuid.UUID] = mapped_column(ForeignKey("client.id"), nullable=False)

    client: Mapped["Client"] = relationship(back_populates="phones")
