from fastapi import APIRouter

from app.auth.routers.status_changer import router as status_changer_router

router = APIRouter(prefix='/api/auth/v1.0')

router.include_router(status_changer_router)
