import httpx
from fastapi import HTTPException

from app.config import settings


class BKIService:
    BASE_URL = settings.BKI_SERVICE_URL

    @classmethod
    async def get_credit_history(cls, inn: str) -> dict:
        async with httpx.AsyncClient() as client:
            response = await client.get(f"{cls.BASE_URL}/GetCreditHistory/{inn}")
        if response.status_code != 200:
            raise HTTPException(
                status_code=500, detail="Отсутствие соединения с сервером"
            )

        return response.json()
