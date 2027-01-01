# Tempo: Technical Design Document (TDD)

*2026-12-11*

The backend is written in Java with Spring Boot; the interface uses React and the database is PostgreSQL. Each choice is listed below with its reason and the rejected alternatives.

## Decisions

| Topic | Choice | Why | Rejected alternatives |
|---|---|---|---|
| Overall architecture | Modular monolith | Manageable for a single developer; modules keep it organized when V2 and V3 are added | Classic monolith: dependencies grow with size. Microservices: heavy for one person; communication between services and debugging are hard |
| Code architecture | Layered (Controller, Service, Repository). Ports and adapters for file import and AI | Layers are enough for simple operations; interfaces give flexibility for external parts that may change | Hexagonal everywhere: more classes, slows V1 down. Clean Architecture: heavy for this scale |
| API | REST | Simple and widespread; web and mobile use the same API | GraphQL: flexible screens, but caching and security get harder. gRPC: cannot be used directly from the browser |
| Database | PostgreSQL. Docker in development, Neon in production | The data is relational and analysis needs computation | MySQL: more limited in advanced queries. MongoDB: user, friend and challenge relationships are hard |
| Data access | Spring Data JPA (Hibernate) | The most common approach, little code for simple CRUD. Analysis queries can be written in SQL through JPA when needed | JdbcTemplate: full control, but repetitive code for simple operations. jOOQ: extra tool and setup, less common |
| Build tool | Maven | Fixed conventions, very common in the Spring world, many examples and resources | Gradle: shorter syntax and usually faster builds, but a longer learning curve. Switching later is possible but tedious |
| Schema management | Flyway | Every change is a numbered SQL file, history is visible in Git, same schema in every environment | Liquibase: more complex than this project needs. Hibernate ddl-auto: keeps no change history, not recommended for serious projects |
| Testing | Integration tests with Spring Boot Test and Testcontainers (real PostgreSQL). JUnit unit tests for calculations | Queries, Flyway migrations and REST endpoints are tested against the same database as production | H2 (in-memory database): behaves differently from PostgreSQL, errors surface late. E2E tests: not in V1, considered once the interface settles |
| Deployment | V1: Docker Compose locally. First live release: Cloudflare Pages for the interface, Google Cloud Run for the backend (Render if card issues arise), Neon for the database | A live demo and cloud experience can be shown in interviews. The backend is packaged with Docker, so moving between platforms is easy | Render: easy, but the free service takes about a minute to wake up. Oracle Cloud: you manage the server yourself. Fly.io: a 256 MB machine is small for Spring Boot |
| Interface | React and TypeScript | A separate interface is natural for REST, many chart libraries, easy move to React Native for mobile | Thymeleaf: single project, but weak for mobile and interactive screens. Vue or Angular: would do the same job |
| Authentication | JWT: short-lived access token and refresh token, with Spring Security | Works the same on web and mobile; the server keeps no session | Sessions and cookies: simple for web, hard on mobile. External provider: goes against the learning goal |
| Password storage | BCrypt | Common, well documented, secure enough | Argon2id: newer but needs an extra library. scrypt. PBKDF2: usually only when FIPS is required |
| Git | Single repository (backend, frontend, docs folders), GitHub Flow, consistent commit messages (feat, fix, docs) and GitHub Actions (after the first tests) | The whole project is visible at one link, documents sit next to the code, PR history is readable | Separate repositories: one feature needs separate PRs in two repositories. Git Flow: heavy for one person. Committing directly to main: no review |
| AI | Open-source model without training (RAG), as a separate service. Rules set the limits | There is no training data in the first months; RAG feeds knowledge to a ready-made model | Rules only: limited personalization. Hosted API: cost, and data leaves the system. Fine-tuning: to be tried once real data accumulates |

## Architecture

V1 is a single Spring Boot application; AI becomes a separate service in V2.

```mermaid
flowchart LR
    web["Web app<br/>React, TypeScript"] -->|REST, JWT| backend
    subgraph backend["Spring Boot, modular monolith"]
        user["User<br/>sign-in, JWT"]
        workout["Workout<br/>logging, import"]
        race["Race<br/>calendar"]
        analytics["Analytics<br/>totals, charts"]
    end
    backend -->|SQL| db[("PostgreSQL<br/>Docker, Neon")]
    backend -.->|port| ai["AI service (V2)<br/>open-source model, RAG"]
```

The interface talks to Spring Boot over REST. Rules define the limits of a plan, the AI service personalizes it within those limits, and the two communicate through an interface (port).

## Data Model

Values common to all sports live in the `workout` table; sport-specific values are in separate tables. Units are fixed: distance in meters, duration in seconds, weight in kg. Pace, speed and SWOLF are calculated, not stored.

```mermaid
erDiagram
    user_account ||--o{ workout : has
    user_account ||--o{ race : has
    user_account ||--o{ ftp_history : has
    workout ||--o{ strength_set : contains
    workout ||--o| run_details : has
    workout ||--o| bike_details : has
    workout ||--o| swim_details : has
```

| Table | Columns | Notes |
|---|---|---|
| user_account | id, email, password_hash, created_at | Email is unique; password is hashed with BCrypt |
| workout | id, user_id, sport, started_at, duration_seconds, distance_meters, steps, avg_heart_rate, rpe, note, source, fingerprint | sport: RUN, WALK, CYCLE, SWIM, STRENGTH. source: MANUAL or FILE. fingerprint prevents uploading the same workout twice |
| strength_set | id, workout_id, exercise, set_order, reps, weight_kg | A strength workout has many sets |
| run_details | workout_id, avg_cadence_spm | Optional. Cadence can be calculated if step count exists |
| bike_details | workout_id, avg_cadence_rpm, avg_power_watts | Optional, requires a power meter |
| swim_details | workout_id, pool_length_m, lengths, total_strokes | Pool only. SWOLF = time per length + strokes per length |
| ftp_history | id, user_id, watts, measured_at | FTP belongs to the athlete and changes over time. Average power to FTP ratio and FTP progress are derived from it |
| race | id, user_id, name, race_date, sport, distance_meters | Adding a race is optional |

## V1 API Endpoints

Rules: paths start with `/api/v1` and use plural nouns. User identity is read from the JWT, not the URL, and every query is limited to that user. Lists are paginated with `?page=0&size=20`. Errors use the Problem Details format (RFC 9457). Requests and responses are defined with DTOs, and endpoints are documented with springdoc OpenAPI.

| Method | Path | Description |
|---|---|---|
| POST | /auth/register | Creates a new account |
| POST | /auth/login | Signs in, returns access and refresh tokens |
| POST | /auth/refresh | Renews the access token |
| POST | /auth/logout | Invalidates the refresh token |
| GET | /workouts | Lists workouts (sport, from, to filters) |
| POST | /workouts | Adds a workout (sets and sport-specific details in the body) |
| GET | /workouts/{id} | Returns one workout |
| PUT | /workouts/{id} | Updates a workout |
| DELETE | /workouts/{id} | Deletes a workout |
| POST | /workouts/import | Imports a workout from a GPX, TCX or FIT file |
| GET | /races | Lists races (upcoming=true returns upcoming ones) |
| POST | /races | Adds a race |
| PUT | /races/{id} | Updates a race |
| DELETE | /races/{id} | Deletes a race |
| GET | /ftp | Lists FTP history |
| POST | /ftp | Adds a new FTP value |
| GET | /stats/summary | Weekly or monthly totals (period, sport) |
| GET | /stats/trend | Change over time (sport, metric: pace, speed, cadence, power, swolf) |
| GET | /stats/strength | Weight and volume progress per exercise (exercise) |
| GET | /stats/consistency | Weekly training days and week streak |
| GET | /stats/load | Weekly load change (percent) |
| GET | /stats/records | Personal records |
| GET | /stats/heart-rate | Heart rate change at the same pace |

## Open Decisions

- [ ] AI service: model and runtime (before V2)
