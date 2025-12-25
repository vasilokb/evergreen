from fastapi import APIRouter

from app.scoring.routers.early_repayment import router as early_repayment_router
from app.scoring.routers.profitability import router as profitability_router
from app.scoring.routers.score_history import router as score_history_router
from app.scoring.routers.bki import router as bki_router
from app.scoring.routers.score_point import router as score_point_router
from app.scoring.routers.turnover import router as turnover_router
from app.scoring.routers.financial_data import router as financial_data_router
from app.scoring.routers.scoring import router as scoring_router

router = APIRouter()

router.include_router(early_repayment_router)
router.include_router(profitability_router)
router.include_router(score_history_router)
router.include_router(bki_router)
router.include_router(score_point_router)
router.include_router(turnover_router)
router.include_router(financial_data_router)
router.include_router(scoring_router)
