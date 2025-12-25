from fastapi import APIRouter

from app.client.routes.clients import router as clients_router
from app.client.routes.dictionaries import router as dictionaries_router
from app.client.routes.search import router as search_router

router = APIRouter(prefix="/api/client/v1.0", tags=["client"])

router.include_router(clients_router)
router.include_router(dictionaries_router)
router.include_router(search_router)
