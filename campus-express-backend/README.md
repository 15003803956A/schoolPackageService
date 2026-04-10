# Campus Express Backend

Spring Boot + MySQL backend for the Vue campus-express frontend in `D:\AAA\vue代码`.

## Stack

- Java 17
- Spring Boot 2.6.13
- MyBatis-Plus
- Druid
- MySQL 8
- JUnit 5 + MockMvc

## Database

Default runtime database:

- host: `localhost`
- port: `3306`
- database: `campus_express`
- username: `root`
- password: `123456`

Test database:

- database: `campus_express_test`

Both databases were created locally.

## Run

```bash
mvn spring-boot:run
```

Default port is `8080`.

The backend exposes the frontend contract under `/api`, for example:

- `POST /api/auth/login`
- `GET /api/tasks`
- `GET /api/notifications`

## Frontend switch

In the Vue frontend, set:

```env
VITE_USE_MOCK=false
```

If the frontend and backend are served separately during development, make sure the frontend dev server proxies `/api` to `http://localhost:8080`.
