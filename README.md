# DevConnect REST API

DevConnect is a Spring Boot API for developer profiles and collaborative projects. This implementation completes the Developer and Project modules for Spring Boot Lab 01, using DTOs at the HTTP boundary and Spring Data JPA for persistence.

## Implemented functionality

### Developer module

- Create, list, retrieve by ID, full update (`PUT`), and partial update (`PATCH`) developer profiles.
- Search developers by skill name, case-insensitively.
- Enforce unique email addresses and phone numbers.
- Return profile DTOs with skill names and the developer's project count.

### Project module

- Create, list, retrieve by ID, full update (`PUT`), and partial update (`PATCH`) projects.
- Search projects by technology/skill name.
- Retrieve projects for a developer, whether they own or belong to them.
- Persist project ownership and membership through `ProjectMember` records.

### DTOs, validation, and relationships

- Controllers accept request DTOs and return response DTOs; persistence entities are not exposed by the API.
- Services map DTOs to entities, resolve developer IDs through the developer repository, and map saved entities back to DTOs.
- Developer and project skills are persisted `Skill` entities. Submitted skill names reuse matching records or create new ones in the `General` category.
- Project responses expose bounded member summaries (`developerId`, `role`, and `joinedAt`). The owner has the `OWNER` role; submitted member IDs receive the `CONTRIBUTOR` role.
- Bean Validation checks required fields, email and phone formats, URL formats, lengths, and numeric ranges.

## API endpoints

Base URL: `http://localhost:8080`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer |
| `GET` | `/api/v1/developers` | List developers |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer |
| `PUT` | `/api/v1/developers/{id}` | Replace writable developer fields |
| `PATCH` | `/api/v1/developers/{id}` | Update selected developer fields |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill |
| `POST` | `/api/v1/projects` | Create a project |
| `GET` | `/api/v1/projects` | List projects |
| `GET` | `/api/v1/projects/{id}` | Retrieve a project |
| `PUT` | `/api/v1/projects/{id}` | Replace writable project fields |
| `PATCH` | `/api/v1/projects/{id}` | Update selected project fields |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by skill |
| `GET` | `/api/v1/projects/developers/{id}` | List projects owned by or involving a developer |

Empty lists and search results return `200` with `[]`. Unknown resource IDs return `404`. Duplicate developer contact details return `409`; invalid payloads or unknown owner/member IDs return `400`.

## Request and response contracts

### Developer

Create and `PUT` requests accept `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `skills` (skill names), `githubUrl`, and `linkedinUrl`. The first five fields are required. Generated IDs, timestamps, and project counts are server-controlled.

Responses include `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (names), `activeProjectCount`, `createdAt`, and `updatedAt`.

### Project

Create and `PUT` requests accept `projectTitle`, `description`, `ownerId`, `members` (developer ID list), `skills` (skill names), and `githubUrl`. `projectTitle` and `ownerId` are required.

Responses include `projectId`, `projectTitle`, `description`, `ownerId`, `members` (bounded member summaries), `skills` (names), `githubUrl`, `createdAt`, and `updatedAt`.

### Update behavior

- `PUT` replaces writable fields; omitted optional fields are cleared or set to empty lists.
- `PATCH` leaves omitted fields unchanged. Explicit `null` clears nullable URLs, descriptions, and skill lists.
- Setting project `members` to `null` clears contributors while retaining the owner's membership. Required fields cannot be set to `null`.

## Configuration and verification

The application uses PostgreSQL at runtime. Configure the connection through environment variables; credentials are not stored in the repository:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnect"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<local database password>"
.\mvnw.cmd spring-boot:run
```

Run the automated integration tests with:

```powershell
.\mvnw.cmd clean test
```

The tests use an isolated in-memory H2 database and exercise both modules over HTTP, including CRUD, PATCH semantics, skill searches, project relationships, duplicate profiles, missing IDs, and DTO responses. The suite passes with 2 tests and no failures. Persistence across a PostgreSQL application restart has not yet been verified.

An API request checklist is available in [docs/api-request-checklist.md](./docs/api-request-checklist.md).
