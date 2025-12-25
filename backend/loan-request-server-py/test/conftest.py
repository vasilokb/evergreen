import asyncio
import os
import pytest
import pytest_asyncio
from fastapi.testclient import TestClient
from sqlalchemy import NullPool
from sqlalchemy.ext.asyncio import AsyncSession, async_sessionmaker, create_async_engine
from app.config import get_database_url, settings
from app.dao.session_maker import DatabaseSessionManager, session_manager
from app.main import app
from test.factories import get_all_fakes
from alembic.config import Config
from alembic import command
from app.loan_request.models import Base
from sqlalchemy import create_engine

TEST_DB_URL = os.getenv("TEST_DB_URL", get_database_url(for_tests=True))

test_engine = create_async_engine(
    TEST_DB_URL,
    future=True,
    echo=True,
    poolclass=NullPool,
)

TestingSessionLocal = DatabaseSessionManager(
    async_sessionmaker(
        bind=test_engine,
        autocommit=False,
        autoflush=False,
        expire_on_commit=False,
        class_=AsyncSession,
    ))


async def override_db():
    async with TestingSessionLocal.create_session() as session:
        yield session


@pytest_asyncio.fixture
async def session():
    async with TestingSessionLocal.create_session() as session:
        yield session


@pytest_asyncio.fixture
async def client():
    app.dependency_overrides = {}
    app.dependency_overrides[session_manager.get_session] = override_db
    app.dependency_overrides[session_manager.get_transaction_session] = override_db
    with TestClient(app) as client:
        yield client


@pytest.fixture(autouse=True,scope="function")
def migrations():
    _database_url_sync = settings.TEST_DB_URL.replace("postgresql+asyncpg", "postgresql+psycopg")
    alembic_cfg = Config("alembic.ini")
    alembic_cfg.set_main_option("sqlalchemy.url", _database_url_sync)
    command.upgrade(alembic_cfg, "head")
    sync_engine = create_engine(_database_url_sync)
    Base.metadata.create_all(sync_engine)
    yield
    Base.metadata.drop_all(sync_engine)


@pytest_asyncio.fixture(scope='function')
async def seeded_refs(session):
    fakes = await get_all_fakes()
    session.add_all(fakes)
    await session.commit()
    return {i.__class__.__name__.lower(): i for i in fakes}
