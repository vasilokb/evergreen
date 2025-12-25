from fastapi import FastAPI

from app.scoring.router import router as scoring_router

app = FastAPI()

app.include_router(scoring_router)
