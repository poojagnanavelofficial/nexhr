# NEXHR — Enterprise Employee Management System

NEXHR is a portfolio-grade employee management platform built with React, TypeScript, Java, Spring Boot and PostgreSQL.

> **Implementation status:** Phase 1 foundation scaffold. Authentication, employee workflows, attendance, leave management, dashboards, reports and production verification are planned for subsequent phases and are not represented as complete.

## Technology stack

- Frontend: React 18, TypeScript, Vite, Tailwind CSS, React Router, Axios, Recharts, React Hook Form, Zod
- Backend: Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate, Bean Validation, Maven
- Database: PostgreSQL 16, Flyway
- API documentation: springdoc OpenAPI
- Testing: JUnit 5, Spring Boot Test, Vitest, React Testing Library
- Delivery: Docker, Docker Compose, GitHub Actions

## Architecture

```mermaid
flowchart TD
  Browser[React + TypeScript + Tailwind] -->|HTTPS REST JSON| API[Spring Boot REST API]
  API --> SEC[Spring Security + JWT]
  API --> SVC[Service layer]
  SVC --> JPA[Spring Data JPA / Hibernate]
  JPA --> DB[(PostgreSQL)]
  DB --> MIG[Flyway migrations]
```

## Database foundation

Initial migration creates `departments`, `employees`, `users`, `attendance`, `leave_requests` and `audit_logs`, with foreign keys, unique constraints, check constraints and indexes. Hibernate schema auto-generation is disabled; Flyway owns schema changes.

## API documentation

When the backend is running, OpenAPI UI is available at `http://localhost:8080/swagger-ui.html`. Business endpoints will be added in the corresponding implementation phases.

## Local setup

Requirements: Java 17+, Maven 3.9+, Node.js 22+, npm, Docker and Docker Compose.

1. Copy environment template:

   ```bash
   cp .env.example .env
   ```

2. Set a strong `POSTGRES_PASSWORD` and a Base64-encoded random `JWT_SECRET` of at least 32 bytes in `.env`.

3. Start PostgreSQL:

   ```bash
   docker compose up -d postgres
   ```

4. Run the backend:

   ```bash
   cd backend
   mvn spring-boot:run
   ```

5. In another terminal run the frontend:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

Frontend: `http://localhost:5173`  
Backend: `http://localhost:8080`

## Docker

After configuring `.env`:

```bash
docker compose up --build
```

Frontend: `http://localhost:3000`  
Backend: `http://localhost:8080`

Stop services:

```bash
docker compose down
```

Remove local database volume (destructive):

```bash
docker compose down -v
```

## Tests

Backend:

```bash
mvn -f backend/pom.xml test
```

Frontend:

```bash
cd frontend
npm install
npm test
npm run build
```

## CI/CD

GitHub Actions runs backend tests and packaging, frontend tests and production build, then builds container images on pushes and pull requests to `main` and `develop`.

## Security notes

- Never commit `.env` or real secrets.
- Replace local development database credentials before deployment.
- Configure a cryptographically random JWT signing secret.
- Configure the production CORS origin explicitly.
- Public administrator self-registration will not be permitted.

## Screenshots

Screenshots will be added after functional application screens are implemented.

## License

Choose and add an appropriate open-source license before public distribution.
