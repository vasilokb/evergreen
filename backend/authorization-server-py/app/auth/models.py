import uuid
from datetime import datetime
from enum import unique
from typing import List

from sqlalchemy import (
    Boolean,
    DateTime,
    ForeignKey,
    Integer,
    String,
    CheckConstraint,
    Index,
    func
)
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column, relationship
from app.dao.database import Base

CASCADE = "all, delete-orphan" #добавить к связям

class Account(Base):
    """Модель аккаунта"""

    __tablename__ = "account"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    employee_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), nullable=False,default=uuid.uuid4,unique=True)
    login: Mapped[str] = mapped_column(String(255), unique=True, nullable=False)
    password: Mapped[str] = mapped_column(String(255), nullable=False)
    status: Mapped[str] = mapped_column(String(20), default='ACTIVE')
    type: Mapped[str] = mapped_column(String(20), default='EMPLOYEE')
    is_default: Mapped[bool] = mapped_column(Boolean, nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    # position: Mapped["Position"] = relationship(
    #     "Position",
    #     back_populates="account",
    #     uselist=False
    # )
    #
    account_role: Mapped[List["AccountRole"]] = relationship(
        "AccountRole",
        back_populates="account",
    )
    #
    password_history: Mapped[List["PasswordHistory"]] = relationship(
        "PasswordHistory",
        back_populates="account"
    )
    refresh_token: Mapped["RefreshToken"] = relationship(
        "RefreshToken",
        back_populates="account",
        uselist=False
    )
    #
    login_attempts: Mapped["LoginAttempt"] = relationship(
        "LoginAttempt",
        back_populates="account"
    )


    #Ограничения
    __table_args__ = (
        CheckConstraint("status IN ('ACTIVE', 'NOT_ACTIVE', 'BLOCKED')", name="check_user_status"),
        CheckConstraint("type IN ('EMPLOYEE', 'CLIENT')", name="check_user_type"),
        Index("idx_account_login", "login")
    )


class AccountRole(Base):
    """Модель роли аккаунта"""

    __tablename__ = "account_role"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    account_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("account.id"), nullable=False)
    role_id: Mapped[int] = mapped_column(Integer(), ForeignKey("role.id"), nullable=False)
    is_default: Mapped[bool] = mapped_column(Boolean, nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)
    updated_by: Mapped[datetime] = mapped_column(UUID(as_uuid=True), nullable=False)


    # Связи
    account: Mapped["Account"] = relationship(
        "Account",
        back_populates="account_role"
    )
    role: Mapped["Role"] = relationship(
        "Role",
        back_populates="account_role",
        uselist=False
    )


class Role(Base):
    """Модель роли"""

    __tablename__ = "role"

    id: Mapped[int] = mapped_column(Integer(), primary_key=True,default=uuid.uuid4)
    name: Mapped[str] = mapped_column(String(255), nullable=False, default="ADMIN")
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    account_role: Mapped[List["AccountRole"]] = relationship(
        "AccountRole",
        back_populates="role",
        uselist=False
    )

    # Ограничения
    __table_args__ = (
        CheckConstraint("name IN ('ADMIN', 'OPERATOR', 'CLIENT_MANAGER')", name="check_role_name"),
    )


class PasswordHistory(Base):
    """Модель истории паролей аккаунта"""

    __tablename__ = "password_history"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    account_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("account.id"), nullable=False)
    password_old: Mapped[str] = mapped_column(String(255), nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )

    # Связи
    account: Mapped["Account"] = relationship(
        "Account",
        back_populates="password_history",
        uselist=False
    )


class RefreshToken(Base):
    """Модель refresh токена"""

    __tablename__ = "refresh_token"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    account_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("account.id"), nullable=False)
    access_jti: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), nullable=False)
    token_hash: Mapped[str] = mapped_column(String(255), nullable=False)
    active_value: Mapped[str] = mapped_column(String(100), nullable=False, default="ADMIN")
    expiration: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    is_revoked: Mapped[bool] = mapped_column(Boolean, nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    account: Mapped["Account"] = relationship(
        "Account",
        back_populates="refresh_token",
        uselist=False
    )
    # revoked_token: Mapped[List["RevokedToken"]] = relationship(
    #     "RevokedToken",
    #     back_populates="refresh_token",
    # )

    # Ограничения
    __table_args__ = (
        CheckConstraint("active_value IN ('ADMIN', 'OPERATOR', 'CLIENT_MANAGER')", name="check_role_name"),
    )


class RevokedToken(Base):
    """Модель revoked токена"""

    __tablename__ = "revoked_token"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
    ttl: Mapped[datetime] = mapped_column(DateTime, nullable=False)

    # Связи
    # refresh_token: Mapped["RefreshToken"] = relationship(
    #     "RefreshToken",
    #     back_populates="revoked_token",
    #     uselist=False
    # )
    # auth_source: Mapped["AuthSource"] = relationship(
    #     "AuthSource",
    #     back_populates="revoked_token",
    #     uselist=False
    # )


class LoginAttempt(Base):
    """Модель попытки входа"""

    __tablename__ = "login_attempt"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    account_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("account.id"), nullable=False)
    auth_source_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), ForeignKey("auth_source.id"), nullable=False)
    attempt_time: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
    is_successful: Mapped[bool] = mapped_column(Boolean, nullable=False)
    failure_reason: Mapped[str] = mapped_column(String(255), nullable=False)
    failed_attempts: Mapped[int] = mapped_column(Integer, nullable=False)
    locked_until: Mapped[datetime] = mapped_column(DateTime, nullable=False)
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    account: Mapped["Account"] = relationship(
        "Account",
        back_populates="login_attempts",
        uselist=False
    )
    auth_source: Mapped["AuthSource"] = relationship(
        "AuthSource",
        uselist=False
    )


class AuthSource(Base):
    """Модель источника аутентификации"""

    __tablename__ = "auth_source"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True,default=uuid.uuid4)
    employee_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True),ForeignKey("account.employee_id"), nullable=False)
    jti: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), nullable=False)
    device_id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), nullable=False)
    ip_address: Mapped[str] = mapped_column(String(255), nullable=False)
    user_agent: Mapped[str] = mapped_column(String(255), nullable=False)
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
    last_auth_time: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
    is_revoked: Mapped[bool] = mapped_column(Boolean, nullable=False)
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    employee: Mapped["Account"] = relationship(
        "Account",
        uselist=False,
    )



class Position(Base):
    """Модель должности сотрудника"""

    __tablename__ = "position"

    id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name: Mapped[str] = mapped_column(String(100), nullable=False)
    is_deleted: Mapped[bool] = mapped_column(Boolean, nullable=False)

    # Связи
    # account: Mapped[List["Account"]] = relationship(
    #     "Account",
    #     back_populates="position",
    # )



    # Ограничения
    __table_args__ = (
        CheckConstraint("name IN ('Менеджер', 'Кредитный менеджер')", name="check_position_name"),
    )
