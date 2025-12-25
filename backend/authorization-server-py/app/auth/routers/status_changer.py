from fastapi import APIRouter, HTTPException, Depends
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Annotated
from app.dao.client import AccountDAO
from app.auth import schemas

from app.dao.session_maker import SessionDep
from fastapi.responses import JSONResponse
from app.auth.routers.authorization import get_authorized_user_id
from app.auth.services.status_changer import change_status

router = APIRouter(prefix="/employees", tags=["status_changer"])


@router.patch("/{client_id}/status",
              summary="Update status of client",
              )
async def update_status(client_id: str,
                        incoming: schemas.StatusRequest,
                        authorization: Annotated[str | None, Depends(get_authorized_user_id)],
                        session: AsyncSession = SessionDep):
    client_exception = HTTPException(status_code=404, detail="Not Found")
    await change_status(client_id, incoming.status, client_exception, AccountDAO(), session)

    return JSONResponse(content={"message": "Статус обновлен"}, status_code=200, media_type="application/json")
