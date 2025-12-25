from uuid import UUID

from fastapi import APIRouter, HTTPException, Path, Query
from loguru import logger
from sqlalchemy.ext.asyncio import AsyncSession

from app.client.dao import (
    BusinessVolumeDAO,
    ClientDAO,
    ClientRepresentativeDAO,
    FormOwnershipDAO,
    OkvedDAO,
)
from app.client.schemas import (
    AssignManagerResponse,
    BusinessVolumeResponse,
    ClientBKIResponse,
    ClientDetailedResponse,
    ClientInn,
    ClientInnResponse,
    ClientListResponse,
    FormOwnershipResponse,
    OkvedResponse,
    RepresentativeResponse,
    SortOrder,
)
from app.client.services.clients_service import ClientService
from app.dao.session_maker import SessionDep

router = APIRouter(prefix="/clients", tags=["Clients"])


@router.get("/representative/", summary="Получение информации о представителях клиентов",
            response_model=list[RepresentativeResponse])
async def get_representative(session: AsyncSession = SessionDep):
    try:
        return await ClientRepresentativeDAO.find_all(session=session, filters=None)
    except HTTPException as e:
        raise HTTPException(status_code=404, detail="Информация не найдена") from e
    except Exception as e:
        logger.error(f"Ошибка при получении информации о представителях клиентов: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/formownerships/", summary="Получение форм собственности клиентов",
            response_model=list[FormOwnershipResponse])
async def get_form_ownerships(session: AsyncSession = SessionDep):
    try:
        return await FormOwnershipDAO.find_all(session=session, filters=None)
    except HTTPException as e:
        raise HTTPException(status_code=404, detail="Информация не найдена") from e
    except Exception as e:
        logger.error(f"Ошибка при получении форм собственности клиентов: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/okveds/", summary="Возвращает все записи из таблицы okveds", response_model=list[OkvedResponse])
async def get_okveds(session: AsyncSession = SessionDep):
    try:
        return await OkvedDAO.find_all(session=session, filters=None)
    except HTTPException as e:
        raise HTTPException(status_code=404, detail="Информация не найдена") from e
    except Exception as e:
        logger.error(f"Ошибка при получении записей из таблицы okveds: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/business-volume/", summary="Получение категории объемов бизнеса клиентов",
            response_model=list[BusinessVolumeResponse])
async def get_business_volume(session: AsyncSession = SessionDep):
    try:
        return await BusinessVolumeDAO.find_all(session=session, filters=None)
    except HTTPException as e:
        raise HTTPException(status_code=404, detail="Информация не найдена") from e
    except Exception as e:
        logger.error(f"Ошибка при получении категории объемов бизнеса клиентов: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/assignManager/", summary="Получение списка сотрудников с ролью клиентский менеджер",
            response_model=list[AssignManagerResponse])
async def get_assign_manager(session: AsyncSession = SessionDep):
    try:
        return await ClientDAO.find_all_manager_and_count_client(session=session)
    except HTTPException as e:
        logger.error(f"Ошибка при получении списка сотрудников с ролью клиентский менеджер: {e}")
        raise HTTPException(status_code=404, detail="Информация не найдена") from e
    except Exception as e:
        logger.error(f"Ошибка при получении списка менеджеров: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/list/", summary="Получение списка клиентов", response_model=ClientListResponse)
async def get_clients_list(
        session: AsyncSession = SessionDep,
        page: int = Query(1, ge=1, description="Номер страницы для пагинации"),
        limit: int = Query(5, eq=5, description="Максимальное количество клиентов на странице"),
        is_active: bool | None = Query(None, description="Фильтрация по isActive"),
        sort_client_name: SortOrder | None = Query(None, description="Сортировка по имени (ASC или DESC)")
):
    try:
        return await ClientService.get_clients_list(
            session=session,
            page=page,
            limit=limit,
            is_active=is_active,
            sort_client_name=sort_client_name
        )
    except Exception as e:
        logger.error(f"Неизвестная ошибка: {e}")
        raise HTTPException(status_code=500, detail=f"Ошибка: {str(e)}") from e


@router.get("/{clientId}", summary="Получение данных о клиенте по id", response_model=ClientDetailedResponse)
async def get_client_by_id(
        client_id: UUID = Path(..., alias="clientId", description="UUID клиента"),
        session: AsyncSession = SessionDep
):
    try:
        return await ClientService.get_client_detailed_info(session=session, client_id=client_id)
    except Exception as e:
        logger.error(f"Ошибка при получении клиента по id {client_id}: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/data-for-bki/", summary="Получение данных для БКИ", response_model=ClientBKIResponse)
async def get_client_bki(
        client_id: UUID = Query(..., alias="clientId", description="UUID клиента"),
        session: AsyncSession = SessionDep
):
    try:
        return await ClientService.get_client_detailed_info(session=session, client_id=client_id)
    except Exception as e:
        logger.error(f"Ошибка при получении клиента по id {client_id}: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e


@router.get("/egr/", summary="Получение данных по ИНН", response_model=ClientInnResponse)
async def get_client_inn(
        inn: str = Query(..., description="ИНН клиента"),
        session: AsyncSession = SessionDep
):
    try:
        return await ClientDAO.find_one_or_none(session=session, filters=ClientInn(inn=inn))
    except Exception as e:
        logger.error(f"Ошибка при получении клиента по inn: {inn}: {e}")
        raise HTTPException(status_code=500, detail="Внутренняя ошибка сервера") from e
