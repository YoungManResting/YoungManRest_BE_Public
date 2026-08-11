# AGENTS.md

## Scope

- Project: YoungManRest backend.
- Stack: Java 21, Spring Boot 3.5.x, Gradle, JPA, QueryDSL, PostgreSQL, Flyway, Redis, Testcontainers.
- Prefer the smallest change that satisfies the current request.
- Preserve unrelated user changes. Do not reformat, rename, or move unrelated code.

## Commands

```bash
# First local setup only
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml

# Run application (requires local PostgreSQL and Redis)
./gradlew bootRun

# Run all tests (Testcontainers requires Docker)
./gradlew test

# Generate QueryDSL Q-types
./gradlew clean compileJava
```

- The default Spring profile is `local`.
- Local secrets belong in `src/main/resources/application-local.yml`; this file is ignored by Git.
- Shared, non-secret configuration belongs in `src/main/resources/application.yml`.

## Service URLs

| Service | Production origin | Local development origin |
| --- | --- | --- |
| Frontend server | `https://쉬었음.com` | `http://127.0.0.1:3010` |
| Backend API server | `https://api.쉬었음.com` | `http://127.0.0.1:8080` |

- The frontend origin reverse-proxies `/api/*` and `/oauth2/*` to this API, so browser traffic reaches the backend same-origin and the `SESSION` cookie stays on the frontend origin. `api.쉬었음.com` is the API's own origin; allow credentialed CORS only for `app.frontend-url`.
- Production runtime configuration must set `FRONTEND_URL=https://쉬었음.com`, each provider's callback to `https://쉬었음.com/api/auth/oauth2/callback/{registrationId}`, `SESSION_COOKIE_SECURE=true`, and `SESSION_COOKIE_SAME_SITE=None`.
- Register the exact Google, Apple, and GitHub callback URLs under `https://쉬었음.com/api/auth/oauth2/callback/*`. The OAuth round trip must start and end on the frontend origin; a callback on `api.쉬었음.com` cannot read the session cookie and fails with `authorization_request_not_found`. Do not hard-code production origins in shared configuration defaults.
- Login starts at the Spring Security default `/oauth2/authorization/{registrationId}`. Do not move that base URI under `/api/auth`: `OAuth2AuthorizationRequestRedirectFilter` would read sibling paths such as `/api/auth/csrf` as a `registrationId` and fail.

## Repository Layout

```text
src/main/java/com/rest/server/
├── YoungManRestBeApplication.java
├── domain/<domain>/
│   ├── controller/     # REST controllers
│   ├── dto/
│   │   ├── request/    # request DTOs with Bean Validation
│   │   └── response/   # response DTOs
│   ├── entity/         # JPA entities and domain enums
│   ├── exception/      # domain ErrorCode enum, e.g. StudyGroupErrorCode
│   ├── repository/     # Spring Data / QueryDSL persistence code
│   └── service/        # use-case orchestration and transaction boundaries
└── global/
    ├── config/         # cross-cutting Spring configuration
    ├── entity/         # shared persistence base classes
    └── exception/      # shared error contract and exception handling

src/main/resources/
├── application.yml
├── application-local.yml.example
└── db/migration/V<version>__<description>.sql

src/test/java/com/rest/server/
├── domain/<domain>/<same subpackage as the class under test>
├── global/config/      # security and JPA configuration tests
└── global/support/     # ApiSupport, DataJpaSupport, TestContainerSupport
```

- Existing domains: `auth`, `comment`, `file`, `folder`, `github`, `studygroup`, `user`. Not every domain needs every subpackage; add one only when it holds a class.
- `domain/auth/security/` holds the Spring Security integration points (`ApplicationUserPrincipal`, OAuth2/OIDC user services, `OAuthLoginSuccessHandler`, `AppleClientSecretGenerator`). Keep Spring Security wiring there rather than in `global/config/`, which owns `SecurityConfig` and `SessionConfig`.
- Put a domain enum in `entity/` next to the entity that owns it. `studygroup` groups several in `entity/enums/`; follow the surrounding package when adding to an existing domain.

## Code Conventions

- Use 4 spaces; do not add tabs. A few existing files contain stray tabs; do not copy them, and do not reformat unrelated lines to fix them.
- Types: `PascalCase`; methods/fields: `camelCase`; constants: `UPPER_SNAKE_CASE`; packages: lowercase.
- Name by intent. Avoid vague names such as `Helper`, `Util`, `Manager`, or unexplained abbreviations.
- Keep one clear responsibility per class. Keep non-public implementation `private` or package-private.
- Add comments only for non-obvious constraints or rationale.

### Web and errors

- Controllers only validate/translate HTTP input and invoke the service. Do not put business or persistence logic in controllers.
- Annotate controllers with `@RestController` and declare the full path (`/api/...`) on each handler method; there is no class-level `@RequestMapping`.
- Return the response DTO directly when the status is 200, and `ResponseEntity<Void>` when the response has no body.
- Read the caller from `@AuthenticationPrincipal ApplicationUserPrincipal` and reject a null principal or null `userId()` with the domain's `UNAUTHENTICATED` error code.
- Write request and response DTOs as `record` types. Validate request DTOs with Bean Validation and `@Valid`; use `@Validated` on the controller for constraints on individual parameters.
- Use the existing error contract: `ErrorCode`, `RestApiException`, `ErrorResponse`, and `GlobalExceptionHandler`. Each domain declares its own `ErrorCode` enum in `<domain>/exception/`; user-facing messages are written in Korean.
- Do not swallow expected business exceptions or add controller-specific error response formats.

### Domain and persistence

- Entities use `@NoArgsConstructor(access = AccessLevel.PROTECTED)` and meaningful factory methods or builders.
- Change entity state through intention-revealing methods, not public setters.
- Extend `BaseEntity` when created/updated/deleted timestamps are needed.
- Keep JPA table and column mappings aligned with Flyway SQL.
- Never modify an applied Flyway migration. Add the next `V<version>__<description>.sql` file.
- Add JPA relation options (`cascade`, `orphanRemoval`, fetch strategy) only when justified by an actual lifecycle or query requirement.
- Use QueryDSL only for complex or dynamic queries; do not create QueryDSL code for simple ID lookups.
- `@Service` classes are the use-case boundary: annotate each public method with `@Transactional`, or `@Transactional(readOnly = true)` for reads. Do not put `@Transactional` on controllers or repositories.
- Inject collaborators through `final` fields with Lombok `@RequiredArgsConstructor`; do not use field injection.
- Soft-deleted rows are filtered in the query, not in memory: prefer derived queries such as `findByIdAndDeletedAtIsNull`.

## Tests and Verification

- Add or update focused tests with behavior changes.
- Prefer `DataJpaSupport` for JPA tests and `ApiSupport` for service and API tests.
- Place a test in the same subpackage as its subject, e.g. `domain/studygroup/service/StudyGroupServiceTest`. `FlywayMigrationTest` covers the whole schema and stays at `domain/`.
- Use `TestContainerSupport` for PostgreSQL/Redis-dependent tests; never depend on a developer's local database in tests.
- Run `./gradlew test` after code changes.
- For configuration or migration changes, also verify `./gradlew bootRun`.
- Do not disable, weaken, or delete tests merely to make a build pass.

## Guardrails: No Speculative Design

Do not add a structure, dependency, or resource for hypothetical future needs.

- No interface, abstract class, factory, strategy, facade, adapter, mapper, or wrapper without at least two real implementations or consumers.
- No CQRS, event bus, queue, cache, scheduler, feature flag, multi-module split, or microservice for ordinary CRUD.
- No generic filtering/sorting/pagination framework, response wrapper, configuration abstraction, endpoint, database column/index/table, Redis key, or environment variable unless the current requirement needs it.
- Do not add third-party dependencies when JDK, Spring Boot, or existing dependencies solve the requirement.
- Keep refactoring separate from functional changes unless the refactor is required to implement the request safely.

Consider an extension only when at least one is true:

1. The same logic is duplicated in three distinct places.
2. Two or more real implementations/providers exist now.
3. A measured performance, reliability, or security requirement requires it.
4. The product requirement or team explicitly requests it.

## Configuration and Security

- Never commit passwords, tokens, OAuth client secrets, or unapproved production endpoints. The service origins documented above are approved deployment references.
- Keep real local values only in ignored `application-local.yml` or runtime environment variables.
- Keep `application-local.yml.example` executable with non-sensitive local example values.

## Git Hygiene

- Follow branch and commit rules in `README.md`.
- Before handoff, inspect `git diff` and ensure no generated files, local configuration, secrets, or unrelated changes are included.
- Do not commit `build/` or generated QueryDSL sources.
