# DevConnect API — Lab 01

Group A starter: `ayushsharmasst/DevConnect-2`.

This project implements the Developer and Project REST modules with request/response DTOs, service-layer mapping, Spring Data JPA persistence, and PostgreSQL.

## Requirements and local database

- Java 17 or newer
- PostgreSQL
- The Maven wrapper included in this repository

Create a local database named `devconnect`, then set the connection values in PowerShell. Do not put database passwords in source files or commit them.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnect"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your-local-postgres-password>"
.\mvnw.cmd spring-boot:run
```

`DB_URL` defaults to `jdbc:postgresql://localhost:5432/devconnect` and `DB_USERNAME` defaults to `postgres`; `DB_PASSWORD` must be supplied. The local runtime uses Hibernate schema update. Tests use an isolated in-memory H2 database:

```powershell
.\mvnw.cmd test
```

## Endpoints

Base URL: `http://localhost:8080`

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/v1/developers` | Create developer |
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get developer |
| PUT | `/api/v1/developers/{id}` | Replace writable developer fields |
| PATCH | `/api/v1/developers/{id}` | Update selected developer fields |
| GET | `/api/v1/developers/search?skill={skill}` | Search developers by skill |
| POST | `/api/v1/projects` | Create project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Get project |
| PUT | `/api/v1/projects/{id}` | Replace writable project fields |
| PATCH | `/api/v1/projects/{id}` | Update selected project fields |
| GET | `/api/v1/projects/search?skill={skill}` | Search projects by skill |
| GET | `/api/v1/projects/developers/{id}` | List projects where developer is owner or member |

Empty collection and skill-search results return `200` with `[]`. Unknown resource IDs return `404`. Duplicate developer email/phone returns `409`; invalid payloads or unknown owner/member IDs return `400`.

## DTO fields and update semantics

- Developer create/PUT accepts `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience` (a decimal number), `skills` (skill names), `githubUrl`, and `linkedinUrl`. The required fields are name, email, phone number, bio, and years of experience. Skills default to an empty list; URLs may be omitted or null. Skill names are resolved to persisted `Skill` records, creating new names in the `General` category as needed.
- Developer responses include `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, and `updatedAt`.
- Project create/PUT accepts `projectTitle`, `description`, `ownerId`, `members` (developer ID list), `skills` (skill names), and `githubUrl`. `projectTitle` and `ownerId` are required. Owner and member IDs are resolved to persisted developers; skills resolve to persisted `Skill` records, creating new names in the `General` category as needed.
- Project responses include `projectId`, `projectTitle`, `description`, `ownerId`, `members` (bounded summaries containing `developerId`, `role`, and `joinedAt`), `skills` (names), `githubUrl`, `createdAt`, and `updatedAt`. The owner is represented as a project membership with role `OWNER`; submitted member IDs are assigned role `CONTRIBUTOR`.
- Generated IDs and timestamps are server-controlled. A PUT replaces writable fields; omitted optional fields are cleared/defaulted (empty lists for skills/members).
- PATCH leaves omitted properties unchanged. Explicit null clears nullable URLs/descriptions and skill lists. Null for the project member list removes all contributors while retaining its owner membership. Null for required fields (developer name/email/phone/bio/experience, project title/owner) is rejected with `400`. An empty PATCH body is rejected.
- Since projects have no separate status field yet, `activeProjectCount` counts every persisted project where the developer is its owner or a member.

## Verification

`mvnw.cmd test` runs H2-backed HTTP/controller integration tests for both modules, covering create/list/get/PUT/PATCH, skill searches, owner/member project lookup, duplicate developers, missing IDs, DTO responses, and preservation of creation timestamps.

The local PostgreSQL runtime and persistence across a PostgreSQL restart have not been verified in this environment. Before submission, configure your local PostgreSQL instance and complete the manual checks in [docs/api-request-checklist.md](./docs/api-request-checklist.md), including restarting the application and retrieving a previously created record.

Create your own repository and push the completed branch there before submitting; this workspace remains connected to the group starter remote.
