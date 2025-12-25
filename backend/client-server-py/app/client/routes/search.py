from fastapi import APIRouter, Depends, HTTPException
from loguru import logger
from sqlalchemy.ext.asyncio import AsyncSession

from app.client.schemas import ClientSearchQuery, ClientSearchResponse
from app.client.services.clients_service import ClientService
from app.dao.session_maker import SessionDep

router = APIRouter(prefix="/clients", tags=["Clients"])


@router.get("/search/", summary="Поиск клиентов", response_model=ClientSearchResponse)
async def get_search_clients(query_params: ClientSearchQuery = Depends(), session: AsyncSession = SessionDep):
    try:
        return await ClientService.get_search_client(query_params, session)
    except Exception as e:
        logger.error(f"Неизвестная ошибка: {e}")
        raise HTTPException(status_code=500, detail=f"Ошибка: {str(e)}") from e
