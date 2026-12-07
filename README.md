# CampusConnect AI — Starter Repository

A starter scaffold for the junior-college platform discussed in the project blueprint.

## Stack

- **Backend:** Java 21, Spring Boot 3, Spring Security foundation, Spring Data JPA, PostgreSQL, Flyway
- **Messaging:** Apache Kafka (Spring Kafka; local KRaft broker in Docker Compose)
- **Cache:** Redis (Spring Data Redis)
- **AI service:** Python, FastAPI, LangGraph starter workflow
- **Frontend:** React + Vite
- **Local infrastructure:** Docker Compose

> This is a learning and implementation starter, not a finished college management product.
> Authentication, role/resource authorization, student workflows, production-grade outbox processing,
> document ingestion, model inference, frontend pages, privacy controls and deployment hardening
> must be completed and tested before real student data is used.

## Repository layout

```text
campusconnect-ai-starter/
├── backend/                 # Spring Boot core application
├── ai-service/              # FastAPI + LangGraph service
├── frontend/                # React web client
├── infra/                   # Local infrastructure configuration
├── docs/                    # Architecture and implementation notes
├── .env.example
└── docker-compose.yml
```

## Prerequisites

- Java 21
- Maven 3.9+
- Python 3.11+
- Node.js 20+
- Docker Desktop / Docker Engine with Compose

## 1. Configure local environment

Copy `.env.example` to `.env` and adjust values if needed.

```bash
cp .env.example .env
```

The defaults are for local development only. Never reuse them in production.

## 2. Start infrastructure

```bash
docker compose up -d postgres redis kafka
```

Services:
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`
- Kafka: `localhost:9092`

## 3. Run the Spring Boot backend

```bash
cd backend
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

If Maven Wrapper has not been generated in your environment, install Maven and run `mvn spring-boot:run`.

Health endpoint: `http://localhost:8080/actuator/health`

### Provision and test the initial admin

The backend provisions the first admin at startup when both `ADMIN_EMAIL` and
`ADMIN_PASSWORD` are set. The password must be at least 12 characters and no
more than 72 UTF-8 bytes. It is stored using BCrypt. Provisioning is skipped
when both variables are unset; an existing admin is not replaced or duplicated.

In PowerShell, from the `backend` directory, set the bootstrap credentials and
JWT signing secret in the same terminal used to start the backend:

```powershell
$env:ADMIN_EMAIL = "admin@example.com"
$securePassword = Read-Host "Initial admin password" -AsSecureString
$env:ADMIN_PASSWORD = (New-Object System.Net.NetworkCredential("", $securePassword)).Password

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

mvn spring-boot:run
```

Keep the JWT secret unchanged while testing, or previously issued tokens will
stop working. Do not commit credentials or secrets to the repository.

Use Postman to log in:

```http
POST http://localhost:3000/api/auth/login
Content-Type: application/json
```

```json
{
  "email": "admin@example.com",
  "password": "<the password entered above>"
}
```

Copy the returned token and test the protected dashboard:

```http
GET http://localhost:3000/api/admin/dashboard
Authorization: Bearer <token>
```

The dashboard should return a success response with `"role": "ADMIN"`. Without
a valid token, the protected endpoint should return `401 Unauthorized`; a valid
token belonging to a non-admin should return `403 Forbidden`.

The React admin console is available at `http://localhost:5173/admin/login`.
After signing in, use its tabs to edit the college profile and add, edit, publish,
or hide faculty, academic streams, and announcements. All admin content endpoints
require the same bearer token. Hide operations deactivate or unpublish records
instead of permanently deleting them.

Admin content API:

- `GET /api/admin/content` — load all editable public content.
- `PUT /api/admin/college` — update the college profile.
- `POST`, `PUT /{id}`, `DELETE /{id}` under `/api/admin/faculty`,
  `/api/admin/streams`, and `/api/admin/announcements` — create, update, and hide
  records.

## 4. Run the AI service

```bash
cd ai-service
python -m venv .venv
# Windows: .venv\Scripts\activate
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

Health endpoint: `http://localhost:8000/health`
Chat endpoint: `POST http://localhost:8000/api/v1/chat`

The starter LangGraph workflow is intentionally small and does not call an LLM yet.
Add a Hugging Face/open-source model after selecting one through quality, license,
hardware and latency benchmarking.

## 5. Run the React frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend: `http://localhost:5173`

## 6. Verify the local services

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8000/health
```

Redis ping:

```bash
docker compose exec redis redis-cli ping
```

Kafka topic listing (inside broker):

```bash
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:9092 --list
```

## Important architecture rules

1. PostgreSQL is the source of truth.
2. Spring Boot owns business rules and authorization.
3. The Python service owns AI orchestration and retrieval; it must call authorized Spring APIs for protected data.
4. Kafka is for durable asynchronous events, not every synchronous HTTP request.
5. Redis is a cache/ephemeral-state layer, not the permanent store for marks, attendance or fees.
6. Use an outbox + idempotent consumers before relying on events for important business workflows.
7. Never let an LLM decide authorization, admissions, grades, attendance or fee adjustments.
8. Use synthetic data during development. Do not load real student data until security, privacy and institutional approvals are complete.

## Suggested first implementation milestone

- [ ] Confirm the college's board, streams, class/section model and attendance rules.
- [ ] Finalize ER diagram and migrations.
- [ ] Implement authentication and resource-level authorization.
- [ ] Implement students, guardians, faculty and academic setup.
- [ ] Implement attendance and timetable.
- [ ] Add Redis cache-aside for public course information.
- [ ] Add Kafka outbox and one notification consumer.
- [ ] Build the corresponding React screens.
- [ ] Add RAG over approved public college documents.
