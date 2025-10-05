# Blog App

Учебный блог на Java Spring Boot + React. Запуск всего стека через Docker Compose.

## Быстрый старт (Compose)

Требования: Docker Desktop (или Docker Engine) и Docker Compose v2.

1) Запуск всего проекта из корня репозитория:

```bash
docker compose up -d --build
```

2) Открыть приложение:

- UI (Frontend): http://localhost:8080
- API (Backend): http://localhost:8088/api (опционально, для прямых вызовов)

Бэкенд проверка: http://localhost:8088/api/health

База данных доступна локально на `localhost:5432` (user: `blog`, password: `blog`, db: `blog`). Данные хранятся в volume `db-data`.

По умолчанию поднимутся сервисы:
- `db` — PostgreSQL 16
- `backend` — Spring Boot (порт внутри 8080, проброшен на 8088)
- `frontend` — Nginx со статикой SPA (порт 80, проброшен на 8080)

## Полезные команды

```bash
# Логи конкретного сервиса
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f db

# Статус контейнеров
docker compose ps

# Пересобрать только один сервис
docker compose build backend && docker compose up -d backend

# Остановить всё
docker compose down

# Полный сброс с удалением данных БД (volume)
docker compose down -v
```

## Демонстрационные пользователи

Скрипты миграций создают несколько пользователей и постов. Для быстрого входа можно использовать, например:

- email: `alex@example.com`
- пароль: `password`

## Примечания

- Frontend проксирует все запросы вида `/api/*` на `backend` внутри сети Compose (см. `frontend/nginx.conf`). Дополнительной настройки `VITE_API_BASE_URL` для режима Compose не требуется.
- При первом запуске дождитесь прохождения healthcheck у `db`, затем `backend` автоматически применит миграции и станет доступен.
