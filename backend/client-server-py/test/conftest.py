import os

import pytest
import pytest_asyncio
from fastapi.testclient import TestClient
from sqlalchemy import NullPool
from sqlalchemy.ext.asyncio import AsyncSession, async_sessionmaker, create_async_engine

from app.client.models import Base
from app.config import get_database_url
from app.dao.session_maker import DatabaseSessionManager, session_manager
from app.main import app
from test.routers.factories import (
    BusinessVolumeFactory,
    CategoryFactory,
    ClientFactory,
    ClientRepresentativeFactory,
    FormOwnershipFactory,
    OkvedFactory,
)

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


@pytest_asyncio.fixture(autouse=True, scope="function")
async def init_db():
    async with test_engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield
    async with test_engine.begin() as conn:
        await conn.run_sync(Base.metadata.drop_all)


@pytest.fixture
def client():
    app.dependency_overrides = {}
    app.dependency_overrides[session_manager.get_session] = override_db
    app.dependency_overrides[session_manager.get_transaction_session] = override_db
    with TestClient(app) as client:
        yield client


@pytest_asyncio.fixture
async def seeded_refs():
    async with TestingSessionLocal.create_session() as session:
        category = CategoryFactory.create()
        okved = OkvedFactory.create()
        form = FormOwnershipFactory.create()
        rep = ClientRepresentativeFactory.create()
        vol = BusinessVolumeFactory.create()
        session.add_all([category, okved, form, rep, vol])
        await session.commit()
        return {
            "category": category.id,
            "okved": okved.id,
            "form": form.id,
            "rep": rep.id,
            "vol": vol.id,
        }


@pytest_asyncio.fixture
async def create_users(request):
    count = getattr(request, "param", 1)
    async with TestingSessionLocal.create_session() as session:
        users = []
        for _ in range(count):
            category = CategoryFactory.create()
            okved = OkvedFactory.create()
            form = FormOwnershipFactory.create()
            rep = ClientRepresentativeFactory.create()
            vol = BusinessVolumeFactory.create()
            user = ClientFactory.create()
            session.add_all([category, okved, form, rep, vol, user])
            session.add_all(getattr(user, "phones", []))
            users.append(user)
        await session.commit()
        return users if count > 1 else users[0]
