import logging
from uuid import UUID

from fastapi import APIRouter, Path, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession

from app.dao.client import ScoreDAO, ScoreHistoryDAO
from app.dao.session_maker import TransactionSessionDep
from app.scoring.schemas import (
    ScoringResponse,
    ClientFilter,
    ScoringPoint,
    ScoringHistory,
)
from app.scoring.services.scoring_service import ScoringService

router = APIRouter()


@router.post(
    "/api/scoring/v1.0/scores/{clientId}",
    summary="Расчет скор-рейтинга",
    response_model=ScoringResponse,
)
async def calculate_scoring(
    client_id: UUID = Path(..., description="Идентификатор клиента"),
    session: AsyncSession = TransactionSessionDep,
):
    score = await ScoreDAO.find_one_or_none(session, ClientFilter(client_id=client_id))

    if not score:
        raise HTTPException(status_code=404, detail="Данные не найдены")

    try:
        score_point = ScoringService.calculate_score(
            score.account_history,
            score.credit_history,
            score.financial_reports,
            score.cb_history,
        )
        await ScoreDAO.update(
            session, ClientFilter(client_id=client_id), ScoringPoint(score_point)
        )
        await ScoreHistoryDAO.add(
            session, ScoringHistory(client_id=client_id, score_point=score_point)
        )
        await session.commit()

    except Exception as e:
        logging.error(f"Ошибка при расчете скор-рейтинга: {e}")
        raise HTTPException(
            status_code=500, detail="Что-то пошло не так, повторите попытку позже"
        )

    return ScoringResponse(
        client_id=client_id,
        score_point=score_point,
        message="Скор-рейтинг успешно рассчитан и сохранен в базе данных",
    )
