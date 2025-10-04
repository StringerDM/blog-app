# Blog App


Учебный блог на Java Spring Boot + React.


## Быстрый старт
1. Поднять БД:
```bash
cd docker compose up -d
```

2. Бэкенд:
```
cd ../backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

3. Фронтенд:
```
cd ../frontend
cp .env.example .env
npm i
npm run dev
```

Открой: http://localhost:5173

```
---
## Команды для первого запуска
```bash
# 1) БД
cd infra && docker compose up -d


# 2) Бэкенд
cd ../backend
mvn -q -DskipTests package
mvn spring-boot:run -Dspring-boot.run.profiles=dev


# 3) Фронтенд
cd ../frontend
npm i
cp .env.example .env
npm run dev
```

Готово: после запуска на странице Feed увидишь статус Backend health: UP.