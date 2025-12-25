from fastapi import HTTPException, Header
from typing import Annotated
from app.auth.services.jwt_authorization import get_jwt, payload_from_jwt


async def get_authorized_user_id(authorization: Annotated[str | None, Header()] = None):
    """check jwt"""

    authorization_exception = HTTPException(status_code=403, detail="Forbidden")

    if not authorization:
        raise authorization_exception

    jwt_token = await get_jwt(authorization, authorization_exception)
    jwt_payload = await payload_from_jwt(jwt_token, authorization_exception)
    return {"account_jwt": jwt_payload}
