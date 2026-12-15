# DevConnect API — Group C (`DevConnectGroupC`)

Spring Boot Lab 01 REST API for managing **Developer** profiles and **Project** listings using PostgreSQL, Spring Data JPA, and DTOs at the API boundary.

## Setup & Database Configuration

- **Java:** 17+ (compiled with `JAVA_HOME` pointing to JDK 25 / `--release 17`)
- **Database:** PostgreSQL running locally on `localhost:5432` with database `devconnectc` and user `devconnect_c` (ensure `GRANT ALL ON SCHEMA public TO devconnect_c;` on PostgreSQL 15+ so Hibernate `ddl-auto=update` can create/update tables)
- **Credentials:** Do not commit passwords. Set `DB_PASSWORD` in your environment before starting the app:

```powershell
$env:DB_PASSWORD="your_db_password"
.\mvnw.cmd spring-boot:run
```

`src/main/resources/application.properties` reads `spring.datasource.password=${DB_PASSWORD}` and uses `spring.jpa.hibernate.ddl-auto=update`.

## Endpoints

### Developer (`/api/v1/developers`)

| Method | Path | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a developer profile | `201 Created`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full replace of editable fields | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update (non-null fields only) | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill=...` | Search developers by skill (case-insensitive) | `200 OK` |

### Project (`/api/v1/projects`)

| Method | Path | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a project | `201 Created`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{projectId}` | Get project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{projectId}` | Full replace of editable fields | `200 OK`, `404 Not Found` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update (non-null fields only) | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by skill or tech stack | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects associated with a developer | `200 OK`, `404 Not Found` |

## DTO Contracts & Update Semantics

Server-managed fields (`id`, `projectId`, `createdAt`, `updatedAt`, `projectCreatedAt`) are excluded from all request DTOs and preserved on updates. Related entities are represented by IDs or names rather than nested entity graphs to prevent recursive JSON serialization.

### Developer DTOs
- **`CreateDeveloperRequest`**: `name` (required), `email` (required), `bio` (required), `yearsOfExperience` (required), `githubUrl`, `linkedInUrl`, `phoneNumber` (optional, blank normalized to `null`), `city`, `skills` (`List<String>`).
- **`UpdateDeveloperRequest` (`PUT`)**: Replaces all editable fields (`name`, `email`, `bio`, `phoneNumber`, `city`, `skills`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`). Omitted optional fields are cleared/set to `null`.
- **`PatchDeveloperRequest` (`PATCH`)**: Same editable fields as optional. Only non-null fields are applied; omitted or explicit `null` values leave existing fields unchanged.
- **`DeveloperResponse`**: `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills` (`List<String>`), `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

### Project DTOs
- **`CreateProjectRequest`**: `projectTitle` (required), `projectDescription` (required), `ownerId` (required), `skills` (`List<String>`), `techStack` (`List<String>`), `gitHubUrl`, `memberIds` (`List<Long>`).
- **`UpdateProjectRequest` (`PUT`)**: Replaces all editable fields (`projectTitle`, `projectDescription`, `ownerId`, `skills`, `techStack`, `gitHubUrl`, `memberIds`).
- **`PatchProjectRequest` (`PATCH`)**: Same editable fields as optional. Only non-null fields are applied; omitted or explicit `null` values leave existing fields unchanged.
- **`ProjectResponse`**: `projectId`, `projectTitle`, `projectDescription`, `ownerId`, `ownerName`, `skills`, `techStack` (`List<String>`), `gitHubUrl`, `memberIds`, `projectCreatedAt`.

## Verification

- Verified clean compilation via `.\mvnw.cmd test-compile` with zero errors.
- Verified application startup and `GET /health` (`200 OK`).
- End-to-end Postman API checks and restart-persistence verification are pending manual execution.
