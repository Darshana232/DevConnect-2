# DevConnect API: Lab 01

**Name:** Darshana Jain
**Roll No.:** 25bcs10343
**Group:** A (starter: `ayushsharmasst/DevConnect-2`)

For this lab I completed the Developer and Project modules on top of the Group A starter. Every endpoint now runs end to end: HTTP request, then service, then JPA repository, then PostgreSQL, and back. The controllers only work with DTOs, so no entity is ever serialized directly.

Stack: Spring Boot 4.1.2, Java 17, Spring Data JPA (Hibernate), PostgreSQL 16.

## Setup

Create the database and user once:

```sql
CREATE ROLE devconnect_a LOGIN PASSWORD '<password>';
CREATE DATABASE devconnecta OWNER devconnect_a;
```

I took the password out of `application.properties` so it doesn't get committed. To supply it:

1. Copy `application-local.properties.example` to `application-local.properties` in the project root. That file is gitignored.
2. Set the password in it.

The `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` environment variables work too.

```bash
./mvnw spring-boot:run
```

On startup:
- Hibernate creates the tables (`ddl-auto=update`).
- `data.sql` seeds a catalogue of 18 skills (Java, Spring Boot, React, PostgreSQL, …). Every insert is guarded with `NOT EXISTS`, so restarting never duplicates them.

## Endpoints

Base path: `/api/v1`. I kept the routes from the starter.

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/developers` | 201 | 409 email/phone already used, 404 unknown skill id |
| GET | `/developers` | 200 | |
| GET | `/developers/{id}` | 200 | 404 |
| GET | `/developers/search?skill=Java` | 200 | |
| PUT | `/developers/{id}` | 200 | 404, 409 phone used by another developer |
| PATCH | `/developers/{id}` | 200 | 404, 409 phone used by another developer |
| POST | `/projects` | 201 | 404 unknown owner or skill id, 409 owner already has that title |
| GET | `/projects` | 200 | |
| GET | `/projects/{id}` | 200 | 404 |
| GET | `/projects/search?skill=Java` | 200 | |
| GET | `/projects/developers/{id}` | 200 | 404 unknown developer |
| PUT | `/projects/{id}` | 200 | 404, 409 |
| PATCH | `/projects/{id}` | 200 | 404, 409 |
| GET | `/skills` | 200 | |

An invalid body on any POST, PUT or PATCH gives a 400.

`GET /skills` is a small read-only endpoint I added. Developer and project requests refer to skills by ID, so a client needs a way to look those IDs up.

**Status codes.** List and search endpoints return `200 []` when nothing matches. The starter returned 404 for an empty list. I changed that because "no developer knows Rust" is a valid answer, not a missing resource. 404 is reserved for an ID that doesn't exist.

**Error bodies.** 404 and 409 responses use Spring Boot's default error JSON, and the `message` field says what failed, for example `Skill not found with id : [99]`. The service throws `ResourceNotFoundException` or `DuplicateResourceException`, and both are annotated with `@ResponseStatus`.

**Projects by developer.** `/projects/developers/{id}` returns the projects a developer owns plus those they're a member of through `ProjectMember`. The JPQL uses `DISTINCT`, so a project where someone is both owner and member shows up once.

## Request DTOs

### Developer

| Field | POST | PUT | PATCH |
|---|---|---|---|
| `name` | required | required | optional |
| `email` | required, unique | not accepted | not accepted |
| `phoneNumber` | required, unique, E.164 (`+919876543210`) | required | optional |
| `bio` | required | required | optional |
| `yearsOfExperience` | required, 0–60 | required | optional |
| `githubUrl`, `linkedInUrl` | optional | optional | optional |
| `skillIds` | optional | optional | optional |

### Project

| Field | POST | PUT | PATCH |
|---|---|---|---|
| `projectTitle` | required, unique per owner | required | optional |
| `description` | required | required | optional |
| `githubUrl` | optional | optional | optional |
| `ownerId` | required | not accepted | not accepted |
| `techStackIds` | optional | optional | optional |

**Why create and update are separate DTOs.** Email and owner are fixed once the record exists: email identifies the developer, and ownership is decided when the project is created. The update DTOs simply don't have those fields, so the create and update contracts really are different. `id`, `createdAt` and `updatedAt` don't appear in any request DTO.

**Related records are sent by ID.** `ownerId`, `skillIds` and `techStackIds` are all resolved through their repositories before anything is assigned:
- An unknown owner or skill ID returns 404, and the whole request is rolled back.
- Repeated skill IDs are ignored.

**PUT vs PATCH.**
- PUT replaces the full editable state, so an optional field left out of a PUT gets cleared.
- PATCH only applies the fields that are present.
- An explicit `null` in a PATCH is treated the same as an omitted field: nothing changes. With a plain DTO, Jackson deserializes both cases to `null`, so the service can't tell them apart. I'd rather `null` be a no-op than silently wipe data.
- To actually clear something in a PATCH, send `""` for a URL or `[]` for `skillIds` / `techStackIds`.
- Required fields can't be blanked through PATCH.

## Response DTOs

- `DeveloperResponseDTO`: `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (sorted names), `activeProjectCount` (projects owned), `createdAt`, `updatedAt`.
- `ProjectResponseDTO`: `id`, `projectTitle`, `description`, `githubUrl`, `techStack` (sorted names), `owner` as `{ id, name }`, `memberCount`, `createdAt`.
- `SkillResponseDTO`: `id`, `name`, `category`.

Related records only ever appear as names, counts or the `{id, name}` owner summary. That keeps the JSON free of nested entities and of the recursion you get from serializing bidirectional relationships.

## Implementation notes

**Controllers.** They only bind input and pick the status code.

**Services.** They do the request-DTO → entity mapping, resolve IDs through the repositories and enforce the duplicate rules:
- Developer email and phone must be unique.
- An owner can't have two projects with the same title (case-insensitive).

Entity → response mapping uses static `from()` factories, following the instructor's `DeveloperResponseDTO`.

**Project membership.** Creating a project also saves the owner as a `ProjectMember` with role `OWNER`, through the cascade on `Project.members`.

**Repositories.**
- Derived queries handle the duplicate checks, for example `existsByPhoneNumberAndDeveloperIdNot` and `existsByOwner_DeveloperIdAndProjectTitleIgnoreCase`.
- The two skill searches and the projects-by-developer lookup are JPQL. The latter uses `LEFT JOIN p.members`, so projects without extra members still match on the owner.

**Updates use `saveAndFlush`.** `@PreUpdate` only fires on flush. Without it, the response would still show the old `updatedAt`.

### Issues I fixed in the starter

- `ProjectMember.developer` and `ProjectMember.project` were annotated `@ManyToMany` on single-valued fields. Hibernate refuses to start with that, so I changed them to `@ManyToOne`.
- The developer skill JPQL compared `LOWER(s)`, the entity itself, instead of `LOWER(s.name)`.
- I removed the unused native query `findByEmailAndPhoneNumber`. It used the wrong column names and mapped a `COUNT` onto `Optional<Developer>`.
- `DeveloperServiceImpl.getDeveloperById` didn't compile, and `createDeveloper` never saved `yearsOfExperience`.
- `Developer.getActiveProjectCount()` threw an NPE for a freshly created developer, because `projectsOwned` was still null.
- `Project.setTechStack()` appended to the list. It now replaces it, which PUT and PATCH depend on.
- I moved the DB password out of `application.properties`.

## Testing

The Postman collection is in `postman/DevConnect-Lab01.postman_collection.json`: 32 requests, run top to bottom with the Collection Runner. It's written so it can run against any database, any number of times:
- It reads skill IDs from `GET /skills`.
- It generates unique emails and phone numbers per run.
- It takes developer and project IDs from the create responses instead of hardcoding them.

Each request asserts its status code, and the important ones assert on the body as well.

I ran the full collection twice in a row with Newman against a database that already had data. Both runs passed: 30 requests and 46 assertions each, 0 failures. That was before I added the skill-ID requests. I checked those separately with curl.

What was checked:
- Create, get by ID and list for both modules.
- PUT replaces every editable field and keeps the email or owner.
- PATCH changes only the fields that were sent. `{"name": null}` leaves the name alone, `""` clears a URL and `[]` clears skills.
- Skill search is case-insensitive (`JAVA` finds `Java`). A skill nobody has returns `[]`.
- Projects by developer returns owned plus member projects, with no duplicates. Membership was tested by inserting a `project_members` row by hand, since there's no endpoint for it.
- Unknown developer, project or skill IDs return 404. A PATCH that fails on a bad skill ID leaves the record unchanged.
- Duplicate email, duplicate phone on update, and duplicate project title on create and on PATCH all return 409.
- The JSON has no entity fields such as `projectsOwned` or `members`, and no recursion.
- After restarting the app, all the data was still there and the skill seed hadn't duplicated.
- `./mvnw test` passes.

## Not done / out of scope

- **Project members.** There's no endpoint to add or remove members; the lab doesn't ask for one.
- **Skills.** They can only be listed, not created through the API. The catalogue comes from `data.sql`.
- **Out of scope for this lab.** Global exception handling, auth and pagination aren't implemented.
- **Validation.** The starter's create DTO already used Bean Validation, so I kept that style in the new DTOs. Since there's no global handler, a 400 comes back with Spring's default body, without per-field messages.
