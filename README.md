# TaskFlow

A minimal but real task management system. Users can register, log in, create projects, add tasks to those projects, and assign tasks to themselves or others.

**Role:** Backend Developer

## Overview

**Tech Stack:**
- **Language:** Java 21
- **Framework:** Spring Boot 3.4.4
- **Database:** PostgreSQL 16
- **Migrations:** Flyway
- **Auth:** JWT (jjwt) with BCrypt password hashing (cost 12)
- **Build:** Maven
- **Containerization:** Docker with multi-stage build

## Architecture Decisions

- **Spring Boot over Go:** Chose Java/Spring Boot as I'm most productive with it. The Spring ecosystem provides mature, battle-tested solutions for security, data access, and validation out of the box.
- **Flyway for migrations:** Flyway runs automatically on application startup, ensuring the database schema is always in sync with the codebase. No manual migration steps required.
- **JPA with explicit validation:** Using `hibernate.ddl-auto=validate` — JPA validates the entity mappings against the Flyway-managed schema but never modifies it. Schema changes go exclusively through migration files.
- **UUID primary keys:** UUIDs avoid sequential ID enumeration attacks and work well in distributed systems.
- **Stateless JWT auth:** No server-side session storage. The JWT contains `user_id` and `email` claims. 24-hour expiry.
- **Structured error responses:** All errors follow a consistent JSON format. Validation errors include per-field messages. 401 (unauthenticated) and 403 (unauthorized) are properly distinguished.
- **Pagination:** All list endpoints support `?page=` and `?limit=` parameters using Spring Data's `Pageable`.
- **Down migrations:** Stored in `src/main/resources/db/rollback/` as Flyway Community doesn't support auto-undo. Each up migration has a corresponding down script for manual rollback.

### What I intentionally left out
- **Refresh tokens:** Kept auth simple with a single JWT. In production, I'd add refresh token rotation.
- **Rate limiting:** Not implemented for this scope, but would add it via a filter or API gateway.
- **Task creator tracking:** The spec mentions "project owner or task creator" for delete authorization. I track project ownership but didn't add a separate `created_by` column to tasks — currently only project owners can delete tasks.

## Running Locally

Assume you have Docker installed and nothing else.

```bash
git clone <your-repo-url>
cd taskflow
cp .env.example .env
docker compose up --build
```

The API will be available at **http://localhost:8080**.

Migrations run automatically on startup — no manual steps needed. The seed data (test user, project, and 3 tasks) is applied via Flyway migration V2.

## Running Migrations

Migrations are managed by Flyway and run **automatically** when the application starts. No manual intervention required.

To rollback, use the scripts in `src/main/resources/db/rollback/`:
```bash
# Connect to the DB container and run a rollback script
docker compose exec db psql -U taskflow -d taskflow -f /path/to/rollback/V2__seed_data_DOWN.sql
```

## Test Credentials

Seed user credentials for immediate login:

```
Email:    test@example.com
Password: password123
```

## API Reference

### Authentication

#### Register
```
POST /auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}

Response 201:
{
  "token": "eyJhbGciOi...",
  "type": "Bearer",
  "user": {
    "id": "uuid",
    "name": "John Doe",
    "email": "john@example.com"
  }
}
```

#### Login
```
POST /auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123"
}

Response 200:
{
  "token": "eyJhbGciOi...",
  "type": "Bearer",
  "user": {
    "id": "uuid",
    "name": "Test User",
    "email": "test@example.com"
  }
}
```

### Projects

All project endpoints require `Authorization: Bearer <token>`.

#### List Projects
```
GET /projects?page=0&limit=20

Response 200: Paginated list of projects the user owns or has tasks in.
```

#### Create Project
```
POST /projects
Content-Type: application/json

{
  "name": "My Project",
  "description": "Optional description"
}

Response 201:
{
  "id": "uuid",
  "name": "My Project",
  "description": "Optional description",
  "ownerId": "uuid",
  "ownerName": "John Doe",
  "createdAt": "2024-01-01T00:00:00Z",
  "tasks": null
}
```

#### Get Project (with tasks)
```
GET /projects/:id

Response 200: Project details including all tasks.
```

#### Update Project (owner only)
```
PATCH /projects/:id
Content-Type: application/json

{
  "name": "Updated Name",
  "description": "Updated description"
}

Response 200: Updated project.
```

#### Delete Project (owner only)
```
DELETE /projects/:id

Response 204: No Content
```

#### Project Stats (bonus)
```
GET /projects/:id/stats

Response 200:
{
  "projectId": "uuid",
  "byStatus": {
    "todo": 1,
    "in_progress": 1,
    "done": 1
  },
  "byAssignee": {
    "uuid": {
      "name": "Test User",
      "taskCount": 2
    }
  }
}
```

### Tasks

#### List Tasks
```
GET /projects/:id/tasks?status=todo&assignee=<uuid>&page=0&limit=20

Response 200: Paginated, filtered list of tasks.
```

#### Create Task
```
POST /projects/:id/tasks
Content-Type: application/json

{
  "title": "Implement feature",
  "description": "Optional description",
  "status": "todo",
  "priority": "high",
  "assigneeId": "uuid-or-null",
  "dueDate": "2024-12-31"
}

Response 201: Created task.
```

#### Update Task
```
PATCH /tasks/:id
Content-Type: application/json

{
  "title": "Updated title",
  "status": "in_progress",
  "priority": "medium",
  "assigneeId": "uuid",
  "dueDate": "2025-01-15"
}

Response 200: Updated task.
```

#### Delete Task (project owner only)
```
DELETE /tasks/:id

Response 204: No Content
```

### Error Responses

```
400 Validation Error:
{
  "error": "validation failed",
  "fields": {
    "email": "is required"
  }
}

401 Unauthenticated:
{ "error": "unauthorized" }

403 Forbidden:
{ "error": "only the project owner can update this project" }

404 Not Found:
{ "error": "not found" }
```

## What I'd Do With More Time

- **Refresh token rotation:** Add a refresh token endpoint with token revocation to improve security.
- **Task `created_by` field:** Track who created each task to properly implement "project owner OR task creator" delete authorization.
- **WebSocket notifications:** Real-time updates when tasks are assigned or status changes.
- **More comprehensive tests:** Add tests for project CRUD, task update/delete authorization, edge cases, and pagination.
- **API documentation:** Integrate SpringDoc/OpenAPI for auto-generated Swagger docs.
- **Rate limiting:** Add request rate limiting via a servlet filter or Spring Cloud Gateway.
- **Audit logging:** Track all entity changes with timestamps and actor IDs.
- **CORS configuration:** Make CORS origins configurable for frontend integration.
- **Health check endpoint:** Add Spring Actuator for `/health` and `/readiness` probes.
- **CI/CD pipeline:** GitHub Actions for automated testing, building, and deploying Docker images.
