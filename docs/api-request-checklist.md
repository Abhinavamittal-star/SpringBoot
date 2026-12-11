# DevConnect API request checklist

Use Postman or another HTTP client with the base URL `http://localhost:8080`. Create a developer first and use its returned `id` for project requests.

## Developer

1. `POST /api/v1/developers` — expect `201`.

   ```json
   {
     "name": "Ada Lovelace",
     "email": "ada@example.test",
     "phoneNumber": "+15550000001",
     "bio": "Builds thoughtful software.",
     "yearsOfExperience": 8.0,
     "githubUrl": "https://github.com/ada",
     "linkedinUrl": "https://linkedin.com/in/ada",
     "skills": ["Java", "Spring"]
   }
   ```

2. `GET /api/v1/developers` — expect `200` and a list of response DTOs.
3. `GET /api/v1/developers/{id}` — expect `200`; use an unknown ID to verify `404`.
4. `GET /api/v1/developers/search?skill=java` — expect the matching profile; use a missing skill to verify an empty `200` list.
5. `PUT /api/v1/developers/{id}` — send the full writable field set with a changed name or experience; expect `200`, the same ID and creation timestamp.
6. `PATCH /api/v1/developers/{id}` — send `{"name":"Ada Byron"}`; verify other fields are unchanged. Send `{"githubUrl":null}` to clear the URL.
7. `POST /api/v1/developers` with an existing email or phone — expect `409`.

## Projects

1. `POST /api/v1/projects` — expect `201`; use the developer ID as owner and optionally include member IDs.

   ```json
   {
     "projectTitle": "DevConnect API",
     "description": "Find collaborators.",
     "ownerId": 1,
     "members": [],
     "skills": ["Java", "Spring"],
     "githubUrl": "https://github.com/example/devconnect-api"
   }
   ```

   The response represents the owner as a member with role `OWNER`; supplied member IDs are returned with role `CONTRIBUTOR`. Each member summary includes `developerId`, `role`, and `joinedAt`.

2. `GET /api/v1/projects` and `GET /api/v1/projects/{id}` — expect `200` with response DTOs; verify an unknown ID returns `404`.
3. `GET /api/v1/projects/search?skill=spring` — verify matching and nonmatching skills.
4. `GET /api/v1/projects/developers/{id}` — verify projects are returned for both an owner and a member.
5. `PUT /api/v1/projects/{id}` — send all writable fields and verify the ID and creation timestamp stay unchanged.
6. `PATCH /api/v1/projects/{id}` with `{"description":null}` — verify the description clears and omitted fields remain unchanged. Explicit null skills clear the skill list; explicit null members removes contributors while retaining the owner.
7. Try an unknown owner/member ID — expect `400`.

## Persistence

After creating records against PostgreSQL, stop and restart the application, then retrieve those records by ID. The automated test suite uses in-memory H2; it does not replace this local PostgreSQL restart check.
