# NEXHR · Enterprise Employee Management System

[Open NEXHR](https://nexhr-pooja.onrender.com) · [Builds and browser screenshots](https://github.com/poojagnanavelofficial/nexhr/actions)

NEXHR gives employees a self-service workspace for attendance, leave and contact information. Administrators manage the directory, review requests and report on the same PostgreSQL records. The public portfolio deployment uses a Render Docker service and Neon PostgreSQL.

## Architecture

```mermaid
flowchart TD
  Browser["React + TypeScript"] -->|Axios JSON requests| Security["Spring Security and JWT"]
  Security --> Controllers["REST controllers and DTOs"]
  Controllers --> Services["Transactional services"]
  Services --> JPA["Hibernate and Spring Data JPA"]
  Services --> SQL["Parameterized reporting queries"]
  JPA --> DB[(PostgreSQL)]
  SQL --> DB
  Flyway --> DB
```

The public Docker image packages the Vite build into the Spring Boot JAR. Local Compose separates nginx, Spring Boot and PostgreSQL. Both use the same origin for browser API requests. Tailwind, React Router, React Hook Form, Zod and Recharts support the interface.

## Data model

```mermaid
erDiagram
    DEPARTMENTS ||--o{ EMPLOYEES : groups
    EMPLOYEES ||--|| USERS : authenticates
    EMPLOYEES ||--o{ ATTENDANCE : records
    EMPLOYEES ||--o{ LEAVE_REQUESTS : requests
    USERS o|--o{ LEAVE_REQUESTS : reviews
    USERS ||--o{ PASSWORD_RESETS : recovers
    USERS o|--o{ AUDIT_LOGS : identifies
```

Flyway creates the schema from versioned SQL under `backend/src/main/resources/db/migration`. Employee codes and emails are unique. Attendance has a unique employee/date constraint. Transactions lock the employee during check-in and leave submission to serialize conflicting requests. Leave decisions lock the request row. Deactivation preserves employee history.

## Workflows and permissions

| Area | Employee | Administrator |
| --- | --- | --- |
| Identity | Register, sign in, sign out, reset password | Issue a single-use recovery code after verifying the employee's identity |
| Profile | View own job details and update contact information | Add, search, edit and deactivate employees |
| Attendance | Check in and out, review personal history and monthly hours | Filter workplace attendance by employee, department, dates and status |
| Leave | Apply, review history and cancel pending requests | Review requests, approve or reject and record remarks |
| Reporting | Personal summaries | Directory, department totals, daily and monthly attendance, employee totals and leave decisions; CSV and print |

Spring Security verifies JWT signatures and expiry and loads the account from the database. New registrations receive EMPLOYEE access. Logout increments the account's session version and revokes existing tokens. Passwords use BCrypt. The browser keeps its access token in memory. Refreshing the page requires sign-in. Recovery codes expire after 15 minutes and are hashed in PostgreSQL.

Attendance dates follow Asia/Kolkata. Check-in after 09:30 is late. Completed shifts under four hours are half days. Leave counts inclusive calendar days, rejects overlaps with pending or approved leave and retains cancelled applications. Leave summaries record days taken, with no accrual policy implied.

## API

Swagger UI is available at `/swagger-ui.html`. OpenAPI JSON is at `/v3/api-docs`.

| Methods | Routes under /api | Access |
| --- | --- | --- |
| POST | /auth/register, /auth/login, /auth/reset | Public |
| GET, POST | /auth/me (GET), /auth/logout (POST) | Signed in |
| GET, PUT | /dashboard/employee (GET), /profile (PUT) | Own record |
| GET, POST | /employees | Admin |
| GET, PUT, DELETE | /employees/{id} | Admin; DELETE deactivates |
| POST | /employees/{id}/recovery | Admin |
| POST | /attendance/check-in, /attendance/check-out | Own record |
| GET | /attendance/my, /leaves/my | Own history |
| GET | /attendance/{id}, /leaves/{id} | Owner or admin |
| GET | /attendance, /leaves | Admin |
| POST | /leaves | Signed in |
| PUT | /leaves/{id}/approve, /leaves/{id}/reject | Admin other than requester |
| PUT | /leaves/{id}/cancel | Owner of pending request |
| GET | /dashboard/admin | Admin |
| GET | /reports/{kind} | Admin |

List requests accept Spring Pageable parameters `page` (zero-based), `size`, and `sort`. Directory filters include `q`, `department`, `jobTitle`, and `status`. History filters include `employee`, `start`, `end`, and `status`, with `department` for attendance and `type` for leave. Report kinds include employees, departments, attendance, monthly, employee-summary and leaves. Filter leave reports by APPROVED or REJECTED for decision reports.

## Local setup with Docker Desktop on Windows

Open PowerShell and run:

```powershell
git clone https://github.com/poojagnanavelofficial/nexhr.git
cd nexhr
Copy-Item .env.example .env
notepad .env
```

Set POSTGRES_PASSWORD to a private value. Generate JWT_SECRET in PowerShell:

```powershell
$key = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
[Convert]::ToBase64String($key)
$rng.Dispose()
```

Copy the resulting string into JWT_SECRET. To bootstrap your own administrator, set ADMIN_EMAIL and ADMIN_PASSWORD before the first start on an empty database. Use at least 12 characters and no more than 72 UTF-8 bytes. The bootstrap checks only an empty users table.

```powershell
docker compose up --build -d
docker compose ps
docker compose logs backend
```

Open http://localhost:3000. Spring Boot listens on port 8080 and PostgreSQL on port 5432. Use `docker compose down` to stop the stack and retain its named database volume.

## Tests and development

GitHub Actions runs Maven tests against PostgreSQL 16, runs Vitest and React Testing Library, builds both applications, builds the Docker images, and checks a proxied login after restarting the backend. The Chromium acceptance suite uses isolated CI data for employee registration, employee attendance, leave approval, administrator access, report export and a mobile layout check.

For a native development session, start PostgreSQL with `docker compose up -d postgres`. Export DB_URL, DB_USERNAME, DB_PASSWORD and JWT_SECRET to your terminal environment. Use a **separate disposable database for tests**. Integration tests can bootstrap a test account into an empty database.

```sh
cd backend
mvn test
mvn spring-boot:run
```

In another terminal:

```sh
cd frontend
npm install
npm test
npm run dev
npm run build
```

Open http://localhost:5173. Vite proxies /api to localhost:8080.

## Screenshots

The Chromium workflow saves login, employee and administrator views from a running Compose stack. Download the nexhr-screenshots artifact from a completed browser run on the Actions page.

## Repository and deployment

The project is published on the main branch. To contribute, clone the repository, create a feature branch, commit changes, push the branch and open a pull request. The CI workflow is in .github/workflows/ci.yml. The root Dockerfile builds the hosted application. Render reads DB_URL (JDBC), DB_USERNAME, DB_PASSWORD, JWT_SECRET, ADMIN_EMAIL and ADMIN_PASSWORD from its environment. Never commit .env or provider credentials.

## Operational limits and future work

The current workday model assumes a same-day shift. The absence KPI counts active employees without a check-in or approved leave on the selected business day. Historical absence scheduling, holiday calendars and overnight shifts require a scheduling policy. Password recovery uses administrator-assisted delivery. Future improvements include email delivery, SSO, and configurable leave accrual.
