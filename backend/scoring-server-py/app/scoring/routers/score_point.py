import logging
from uuid import UUID

from fastapi import APIRouter, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from app.dao.client import ScoreDAO
from app.dao.session_maker import SessionDep
from app.scoring.schemas import ClientFilter, ScorePointsResponse

router = APIRouter()


@router.get(
    "/api/scoring/v1.0/scorepoint", response_model=ScorePointsResponse)
async def get_scoring_points(
        client_id: UUID = Query(..., description="Идентификатор клиента", alias="clientId"),
        session: AsyncSession = SessionDep
):
    try:
        score_points = await ScoreDAO.find_one_or_none(session, ClientFilter(client_id=client_id))

        if not score_points:
            logging.info(msg="Клиент не найден")
            raise HTTPException(status_code=404, detail="Клиент не найден")

    except Exception as e:
        logging.error(msg=f"Ошибка сервера. Повторите попытку позже: {e}")
        raise HTTPException(status_code=500, detail="Ошибка сервера. Повторите попытку позже")

    return ScorePointsResponse(
        client_id=score_points.client_id,
        scorePoint=score_points.score_point
    )
