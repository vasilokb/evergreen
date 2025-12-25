from typing import Dict, Any
from uuid import UUID
import jwt

from fastapi import HTTPException, Header
from loguru import logger

from app.config import settings


async def get_jwt(
        aut: Header,
        exc: HTTPException) -> str:
    """Find access token or raise exception"""

    try:
        if not "Bearer" in aut:
            raise IndexError
        jwt_token = aut.split()[1]
        return jwt_token

    except IndexError:
        logger.info("Попытка изменить статус аккаунта без права на это")
        raise exc


async def payload_from_jwt(jwt_token: str | UUID,
                             exc: HTTPException) -> Dict[str, Any]:
    """Decode JWT token"""
    algorithm = settings.JWT_ALGORITHM
    secret = settings.JWT_SECRET
    try:
        jwt_payload = jwt.decode(jwt_token, secret, algorithms=[algorithm])
        return jwt_payload
    except jwt.exceptions.DecodeError:
        raise exc
    except jwt.exceptions.ExpiredSignatureError:
        raise exc
