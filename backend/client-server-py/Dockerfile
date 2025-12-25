# Базовый образ
FROM python:3.12-alpine

# Переменные окружения
ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    POETRY_VIRTUALENVS_CREATE=false \
    POETRY_NO_INTERACTION=1 \
    POETRY_HOME=/opt/poetry

# Установка системных зависимостей (для asyncpg нужна libpq)
RUN apk add --no-cache gcc musl-dev libpq-dev curl

# Установка Poetry
RUN curl -sSL https://install.python-poetry.org | python3 - \
    && ln -s ${POETRY_HOME}/bin/poetry /usr/local/bin/poetry

WORKDIR /app

# Копируем только манифесты для кэширования слоёв
COPY pyproject.toml poetry.lock* ./
COPY alembic.ini ./

# Установка только prod-зависимостей (main)
RUN poetry install --only main --with dev --no-ansi && \
    pip install ruff

# Копируем исходники
COPY app ./app
COPY test ./test
# Открываем порт
EXPOSE 8000

# Команда запуска Uvicorn
CMD ["sh", "-c", "alembic -c alembic.ini upgrade head && uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload"]