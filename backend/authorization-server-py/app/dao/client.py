from app.dao.base import BaseDAO
from app.auth.models import Account, RefreshToken, Position, RevokedToken


class AccountDAO(BaseDAO[Account]):
    model = Account


class RefreshTokenDAO(BaseDAO[RefreshToken]):
    model = RefreshToken


class RevokedTokenDAO(BaseDAO[RevokedToken]):
    model = RevokedToken


class PositionDAO(BaseDAO[Position]):
    model = Position
