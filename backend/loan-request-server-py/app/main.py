from fastapi import FastAPI
from app.loan_request.router import router
from contextlib import asynccontextmanager
from aiohttp import ClientSession, ClientTimeout, TCPConnector


@asynccontextmanager
async def set_aiohttp_session(app: FastAPI):
    try:
        app.aiohttp_session = ClientSession(timeout=ClientTimeout(total=1),
                                            connector=TCPConnector(limit=5))
        yield
    finally:
        await app.aiohttp_session.close()


app = FastAPI(lifespan=set_aiohttp_session)

app.include_router(router)
