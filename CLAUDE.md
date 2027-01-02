# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository Layout

Single repository, GitHub Flow. `backend/` is the Spring Boot app, `docs/` holds the
specification, and a `frontend/` (React + TypeScript) is planned but not yet created.

`docs/` is the source of truth for scope, not a historical record:

- `docs/PRD.md` — product goals and the V1-V4 release ladder.
- `docs/SRS.md` — V1 requirements as numbered IDs (FR-1 … FR-22, NFR-1 … NFR-6). Reference
  these IDs when implementing or discussing a feature.
- `docs/TDD.md` — architecture, the full V1 data model, and the complete V1 endpoint list,
  each decision recorded with its rejected alternatives. Read the relevant row before
  changing an architectural choice; the alternatives have already been weighed.

## Commands

All Maven commands run from `backend/`. On Windows use `mvnw.cmd`; the Bash examples below
use `./mvnw`.

```bash
./mvnw spring-boot:run          # run the app; Docker Compose starts Postgres automatically
./mvnw test                     # all tests (starts Testcontainers; Docker must be running)
./mvnw test -Dtest=ClassName    # one test class
./mvnw test -Dtest='ClassName#methodName'   # one test method
./mvnw verify                   # full build with tests
./mvnw package -DskipTests      # build the jar only
```

To run the app against a throwaway Testcontainers database instead of the Compose one, run
`TestTempoBackendApplication` (in `src/test/java`) from the IDE.

Docker Desktop must be running for both `spring-boot:run` and `test`.

## Database and Schema

`spring.jpa.hibernate.ddl-auto` is `validate` and Flyway owns the schema, so Hibernate never
creates or alters tables. Any entity change requires a matching migration in
`backend/src/main/resources/db/migration/` (`V<n>__description.sql`) or the application will
fail to start. That directory is currently empty — the data model in `docs/TDD.md` has not
been migrated yet, so the first schema work means writing `V1__*.sql` by hand.

No datasource URL is configured anywhere. In development `spring-boot-docker-compose` reads
`backend/compose.yaml`, starts `postgres:18`, and injects the connection; in tests
`TestcontainersConfiguration` provides an equivalent container via `@ServiceConnection`.
Adding a connection URL to `application.yaml` would break both paths.

Tests that touch the database need `@Import(TestcontainersConfiguration.class)` alongside
`@SpringBootTest` (see `TempoBackendApplicationTests`). Per `docs/TDD.md`, integration tests
run against real PostgreSQL — H2 was explicitly rejected.

## Dependency Naming (Spring Boot 4 / Testcontainers 2)

The versions here use newer coordinates than most examples and tutorials. Do not "correct"
them toward the older names:

- `spring-boot-starter-webmvc`, not `spring-boot-starter-web`.
- Test support is split per starter — `spring-boot-starter-webmvc-test`,
  `spring-boot-starter-data-jpa-test`, `spring-boot-starter-flyway-test`,
  `spring-boot-starter-validation-test` — rather than a single `spring-boot-starter-test`.
  Adding a starter means adding its `-test` counterpart too.
- `spring-boot-starter-flyway`, not a bare `flyway-core` dependency.
- `org.testcontainers.postgresql.PostgreSQLContainer`, not
  `org.testcontainers.containers.PostgreSQLContainer`, and the artifacts are
  `testcontainers-postgresql` / `testcontainers-junit-jupiter`.

Java 25 is the language level; `spring-boot-starter-parent` manages all versions, so new
dependencies should not carry explicit `<version>` tags.

## API Conventions

From `docs/TDD.md`, applied to every new endpoint:

- Paths start with `/api/v1` and use plural nouns (`PingController` shows the
  `@RequestMapping("/api/v1")` + method-level path split).
- User identity comes from the JWT, never from a path or query parameter, and every query is
  scoped to that user (NFR-4). No user-facing endpoint returns another user's rows.
- Lists are paginated with `?page=0&size=20`.
- Errors use RFC 9457 Problem Details.
- Requests and responses go through DTOs; entities are not exposed directly.
- Endpoints are documented with springdoc OpenAPI.

## Data Model Invariants

Units are fixed at the storage layer: distance in **meters**, duration in **seconds**, weight
in **kg**. Pace, speed, SWOLF, and estimated one-rep max are **calculated on read, never
stored**. Values shared by all sports live in `workout`; sport-specific values belong in the
`run_details` / `bike_details` / `swim_details` side tables, and FTP lives in its own
`ftp_history` table because it belongs to the athlete over time rather than to a workout.

Imported workouts carry a `fingerprint` used to detect duplicate uploads (FR-7), and `source`
distinguishes `MANUAL` from `FILE`. File import (GPX/TCX/FIT) and the future AI service are
the two places `docs/TDD.md` calls for ports and adapters; everywhere else is plain layered
Controller → Service → Repository.

## Git Workflow

Work happens on a branch and merges to `main` through a pull request — nothing is committed
directly to `main`. Commit messages use `feat:`, `fix:`, `docs:`, and `chore:` prefixes;
existing branches are named `feature/<name>` and `docs/<name>`. There is no CI yet;
`docs/TDD.md` plans GitHub Actions once the first tests exist.

## Code Organization

Everything currently sits in the flat `io.github.muratcancakmak.tempo` package (just
`TempoBackendApplication` and `PingController`), while `docs/TDD.md` specifies a modular
monolith with user, workout, race, and analytics modules. The first real feature decides how
that maps to packages.

New code follows **package-by-feature**: each module gets its own package
(`tempo.workout`, `tempo.race`, `tempo.user`, `tempo.analytics`, ...) holding that module's
controller, service, repository, and entity classes together, rather than top-level
`controller` / `service` / `repository` packages.

**Cross-module calls go through the other module's service, never its repository or
entities directly.** This keeps module boundaries enforceable later (e.g. with ArchUnit or
Spring Modulith) and matches the modular-monolith goal in `docs/TDD.md`.
