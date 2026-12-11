# DevConnect API — Group A (`DevConnect-2`)

Spring Boot REST API for the **DevConnect** Developer & Project platform (Group A starter structure retained).

## Project Structure

```
src/main/java/com/devconnect/DevConnect/
├── config/          # Baseline skill DataSeeder
├── controller/      # DeveloperController, ProjectController, SkillController, HealthController
├── dto/             # Request, response, and bounded summary DTOs (developer, project, skill)
├── mapper/          # DtoMapper for entity ↔ DTO conversion
├── model/           # JPA entities (Developer, Project, Skill, ProjectMember, ProjectMemberRole)
├── repository/      # Spring Data JPA repositories with derived & custom JPQL queries
└── service/         # Service interfaces and @Transactional implementations
```

---

## Setup & Database Configuration

### Prerequisites
- Java 17+ (tested on JDK 25 with release target 17)
- Maven Wrapper (`./mvnw` or `.\mvnw.cmd`)
- PostgreSQL running on `localhost:5432`

### 1. Create the Local PostgreSQL Database & User

Run in `psql` as a PostgreSQL superuser:

```sql
CREATE USER devconnect_a WITH PASSWORD 'your_local_password';
CREATE DATABASE devconnecta OWNER devconnect_a;
GRANT ALL PRIVILEGES ON DATABASE devconnecta TO devconnect_a;
```

### 2. Configure Credentials (No Secrets Committed)

`src/main/resources/application.properties` reads credentials from environment variables or an optional gitignored `application-local.properties` file:

**Option A — Environment variables (PowerShell):**
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/devconnecta"
$env:DB_USERNAME="devconnect_a"
$env:DB_PASSWORD="your_local_password"
.\mvnw.cmd spring-boot:run
```

**Option B — Local file `application-local.properties` (gitignored):**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnecta
spring.datasource.username=devconnect_a
spring.datasource.password=your_local_password
```

On first startup, `DataSeeder` seeds 10 baseline skills (`Java`, `Spring Boot`, `PostgreSQL`, `React`, `JavaScript`, `TypeScript`, `Python`, `Docker`, `Kubernetes`, `Git`) if the `skills` table is empty.

---

## API Endpoints

### Health & Skills
| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `GET` | `/health` | Basic health check | `200 OK` |
| `GET` | `/api/v1/status` | Application status metadata | `200 OK` |
| `GET` | `/api/v1/skills` | List available skills | `200 OK` |
| `POST` | `/api/v1/skills` | Create a new skill | `201 Created` (`409` on duplicate name) |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create developer profile | `201 Created`, `400`, `404` (missing skill), `409` (duplicate email/phone) |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` (returns `[]` if empty) |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill (`name` & `count` optional) | `200 OK` (returns `[]` if none match), `400` if blank |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer | `200 OK`, `400`, `404`, `409` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create project (resolves `ownerId`, `techStackSkillIds`, `members`) | `201 Created`, `400`, `404` (missing owner/skill/member), `409` (duplicate title for owner or duplicate member) |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` (returns `[]` if empty) |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by tech stack skill | `200 OK` (returns `[]` if none match), `400` if blank |
| `GET` | `/api/v1/projects/developers/{id}` | List projects owned by or enrolled in by developer | `200 OK`, `404` if developer ID does not exist |
| `PUT` | `/api/v1/projects/{id}` | Full replacement of project | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `200 OK`, `400`, `404`, `409` |

---

## Request & Response DTO Contracts

### Developer DTOs
- **`CreateDeveloperRequestDTO` / `UpdateDeveloperRequestDTO`**:
  - `name` (required, 2–100 chars)
  - `email` (required, valid email, unique across developers)
  - `phoneNumber` (required, E.164 format e.g. `+919876543210`, unique across developers)
  - `bio` (required, max 2000 chars)
  - `githubUrl` (optional URL)
  - `linkedInUrl` (optional URL)
  - `skillIds` (optional `List<Long>` resolved via `SkillRepository`)
  - *PUT behavior*: Replaces all mutable fields; omitted optional fields (`githubUrl`, `linkedInUrl`, `skillIds`) are cleared to `null` / empty. `developerId` and `createdAt` remain unchanged; `updatedAt` refreshes on save.
- **`PatchDeveloperRequestDTO`**:
  - Same fields, all optional.
  - *PATCH null-handling rule*: Omitted fields and explicit JSON `null` values both deserialize to `null` and leave the existing database value unchanged. Sending `""` for optional URLs (`githubUrl`, `linkedInUrl`) clears them to `null`; sending `[]` for `skillIds` clears assigned skills. Sending whitespace-only strings for required fields (`name`, `email`, `phoneNumber`, `bio`) is rejected with `400 Bad Request`.
- **`DeveloperResponse`**:
  - `developerId`, `name`, `email`, `phoneNumber`, `bio`, `linkedInUrl`, `githubUrl`, `skills` (`List<SkillSummaryDTO>`), `ownedProjects` (`List<ProjectSummaryDTO>`), `createdAt`, `updatedAt`.

### Project DTOs
- **`CreateProjectRequestDTO` / `UpdateProjectRequestDTO`**:
  - `projectTitle` (required, 2–150 chars; unique per `ownerId` case-insensitively)
  - `description` (required, max 2000 chars)
  - `ownerId` (required `Long`, resolved via `DeveloperRepository`)
  - `techStackSkillIds` (optional `List<Long>`, resolved via `SkillRepository`)
  - `githubUrl` (optional URL)
  - `members` (optional `List<ProjectMemberRequestDTO>` with `{ developerId, role }`; owner is automatically enrolled with `OWNER` role if omitted)
  - *PUT behavior*: Replaces all mutable fields (`projectTitle`, `description`, `owner`, `techStack`, `githubUrl`, `members`). `projectId` and `createdAt` remain server-controlled and unchanged.
- **`PatchProjectRequestDTO`**:
  - Same fields, all optional.
  - *PATCH null-handling rule*: Omitted fields and explicit JSON `null` values leave existing values unchanged. Sending `""` for `githubUrl` clears it to `null`; sending `[]` for `techStackSkillIds` clears the tech stack.
- **`ProjectResponseDTO`**:
  - `projectId`, `projectTitle`, `description`, `githubUrl`, `owner` (`DeveloperSummaryDTO`), `techStack` (`List<SkillSummaryDTO>`), `members` (`List<ProjectMemberSummaryDTO>`), `createdAt`.

---

## Postman Collection & Verification

Import [`postman/DevConnect-API.postman_collection.json`](postman/DevConnect-API.postman_collection.json) into Postman (set `baseUrl` = `http://localhost:8080`).

### Verification Checks Performed
- **Automated JUnit & MockMvc Tests** (`./mvnw test`): All **13 tests passed** (`DeveloperControllerTest`, `ProjectControllerTest`, `DeveloperServiceImplTest`, `ProjectServiceImplTest`, and `DevConnectApplicationTests` loading full Spring context against PostgreSQL).
- **Live End-to-End API & Restart Persistence Checks** (against PostgreSQL 19 `devconnecta`):
  - Verified baseline seeding of 10 skills (`GET /api/v1/skills`).
  - Verified `POST /api/v1/developers` creation, `GET` list and by-ID retrieval, unknown ID (`404`), and duplicate email/phone conflict (`409`).
  - Verified `PUT` full replacement and `PATCH` partial update confirming untouched fields remain unchanged.
  - Verified `GET /api/v1/developers/search` with matching (`java`) and non-matching (`COBOL`) skills.
  - Verified `POST /api/v1/projects` with resolved `ownerId`, `techStackSkillIds`, and `members`, duplicate project title conflict (`409`), unknown project/developer ID (`404`), `PUT`, `PATCH`, skill search (`spring boot` / `Rust`), and `GET /api/v1/projects/developers/{id}` for both owner and contributor.
  - Stopped and restarted the packaged Spring Boot application (`DevConnect-0.0.1-SNAPSHOT.jar`) and verified updated Developer, Project, and ProjectMember records survived the restart with bounded DTO JSON responses (no recursive entities).
- **Incomplete Work**: None for Developer & Project Lab 01 scope.
