import logging
from uuid import UUID

from fastapi import APIRouter, HTTPException, Path
from sqlalchemy.ext.asyncio import AsyncSession
from app.dao.client import ScoreHistoryDAO, ClientDAO
from app.dao.session_maker import SessionDep
from app.scoring.schemas import ScoreHistoryResponse, ScoreHistoryFilter, ClientFilter

router = APIRouter()


@router.get(
    "/api/scoring/v1.0/scores-history/{clientId}",
    response_model=ScoreHistoryResponse,
)
async def get_score_history(
        clientId: UUID = Path(..., description="Идентификатор клиента"),
        session: AsyncSession = SessionDep,
):
    try:
        client = await ClientDAO.find_one_or_none(
            session,
            ClientFilter(clientId=clientId))
        if not client:
            logging.info("Клиент не найден")
            raise HTTPException(
                status_code=404,
                detail={"message": "Клиент не найден"}
            )

        score_history = await ScoreHistoryDAO.find_one_or_none(
            session,
            ScoreHistoryFilter(clientId=clientId))
        if not score_history:
            logging.info("Данные об изменении скор-рейтинга отсутствуют")
            raise HTTPException(
                status_code=200,
                detail={"message": "Данные об изменении скор-рейтинга отсутствуют"})

    except Exception as e:
        logging.error(f"Ошибка сервера. Повторите попытку позже: {e}")
        raise HTTPException(
            status_code=500,
            detail={"message": "Ошибка сервера. Повторите попытку позже"})

    return ScoreHistoryResponse(
        clientId=clientId,
        scoreDate=score_history.score_date,
        scorePoint=score_history.score_point)
