FROM python:3.14-bookworm

COPY --from=ghcr.io/astral-sh/uv:latest /uv /uvx /bin/

# Переменные окружения
ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=off \
    UV_COMPILE_BYTECODE=1 \
    UV_LINK_MODE=copy

WORKDIR /app
COPY app ./app
COPY migrations ./migrations

## Копируем только манифесты для кэширования слоёв
COPY pyproject.toml uv.lock ./
COPY alembic.ini ./
RUN uv sync
RUN apt-get install libpq-dev

ENV PATH="/app/.venv/bin:$PATH"

# Открываем порт
EXPOSE 8000

