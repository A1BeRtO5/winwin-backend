# winwin-backend

Backend test task implementation for **WinWin.travel** — two Spring Boot microservices (`auth-api` and `data-api`) with PostgreSQL running via Docker Compose.

Author: **Maksym Holubovych**

## Architecture

- **`auth-api`** (`localhost:8080`): Spring Boot service handling user registration (`POST /api/auth/register`), authentication (`POST /api/auth/login`) with BCrypt password hashing and JWT, and protected request processing (`POST /api/process`), calling `data-api` over the internal Docker network (`http://data-api:8081`) and saving records to PostgreSQL.
- **`data-api`** (`localhost:8081`): Spring Boot service exposing `POST /api/transform`, validating the `X-Internal-Token` header, transforming input text, and returning `{ "result": "..." }`.
- **`postgres`** (`localhost:5432`): PostgreSQL 16 database (`authdb`) storing `users` and `processing_log` data with persistent volume `pgdata`.

## Repository Structure
```text
winwin-backend/
├── auth-api /
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── data-api/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── docker-compose.yaml
└── README.md
```

## Configuration (Environment Variables)

Configured in `docker-compose.yaml`:

- `POSTGRES_URL` — JDBC URL for PostgreSQL (`jdbc:postgresql://postgres:5432/authdb`)
- `POSTGRES_USER` — database username (`postgres`)
- `POSTGRES_PASSWORD` — database password (`postgres`)
- `JWT_SECRET` — secret key used to sign/verify JWT tokens in `auth-api`
- `INTERNAL_TOKEN` — shared internal token (`X-Internal-Token`) between `auth-api` and `data-api` (`dev-internal-token` by default)
- `APP_DATA_API_URL` — base URL of `data-api` called by `auth-api` (`http://data-api:8081`)

## Build and Run

**Start all services before testing:**

docker compose -f docker-compose.yaml up -d --build

**Check that all three services are running (postgres, auth-api, data-api) and postgres is healthy:**

docker compose -f docker-compose.yaml ps

**If something goes wrong or you need a clean restart (including the database volume):**

1. Stop and remove containers together with the database volume:

docker compose -f docker-compose.yaml down -v
2. Rebuild and start all services from scratch:

docker compose -f docker-compose.yaml up -d --build

**Stop all services:**

docker compose -f docker-compose.yaml stop

## Verification (Postman)

You can verify the running services (`docker compose -f docker-compose.yaml up -d --build`) using Postman:

1. **Register a user (`201 Created`)**
    - Method: `POST`
    - URL: `http://localhost:8080/api/auth/register`
    - Headers: `Content-Type: application/json`
    - Body (`raw` -> `JSON`):
      `{"email":"test@example.com","password":"password123"}`

2. **Login and get JWT (`200 OK`)**
    - Method: `POST`
    - URL: `http://localhost:8080/api/auth/login`
    - Headers: `Content-Type: application/json`
    - Body (`raw` -> `JSON`):
      `{"email":"test@example.com","password":"password123"}`
    - Copy the returned JWT token from the response.

3. **Call protected `/api/process` with Bearer token (`200 OK`)**
    - Method: `POST`
    - URL: `http://localhost:8080/api/process`
    - Authorization: Type `Bearer Token`, paste the JWT token into **Token**
    - Headers: `Content-Type: application/json`
    - Body (`raw` -> `JSON`):
      `{"text":"hello winwin"}`

4. **Call `/api/process` without token (`403 Forbidden`)**
    - Method: `POST`
    - URL: `http://localhost:8080/api/process`
    - Authorization: Type `Bearer Token` with an empty **Token** field (or `No Auth`)
    - Headers: `Content-Type: application/json`
    - Body (`raw` -> `JSON`):
      `{"text":"hello winwin"}`

5. **Call `data-api` directly without valid `X-Internal-Token` (`403 Forbidden`)**
    - Method: `POST`
    - URL: `http://localhost:8081/api/transform`
    - Headers: `Content-Type: application/json` (do not send a valid `X-Internal-Token`)
    - Body (`raw` -> `JSON`):
      `{"text":"hello"}`

6. **Inspect persisted records in PostgreSQL**
   ```bash
   docker exec -it winwin-postgres psql -U postgres -d authdb -c "SELECT id, user_id, input_text, output_text, created_at FROM processing_log;"
   docker exec -it winwin-postgres psql -U postgres -d authdb -c "SELECT id, email, password_hash FROM users;"