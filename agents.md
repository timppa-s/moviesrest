# Agent Guide

## Project overview

MoviesRest is a standalone REST API for managing movie records. Its business domain is a small movie catalogue: clients can list, search, retrieve, summarize, create, import, replace, and delete movies. A movie includes its title, release year, genres, age limit, rating, actors, director, and synopsis. Data is persisted locally in a file-backed H2 database.

## Architecture 

The application is a single Spring Boot service with a feature-oriented `movie` package:

- `MovieController` handles HTTP routing and request validation.
- `MovieService` maps API requests to domain entities, applies business operations, and defines transaction boundaries.
- `MovieRepository` uses Spring Data JPA for persistence.
- `Movie` and `PersonName` are JPA domain types.
- `MovieRequest`, `PersonNameRequest`, and `MovieResponse` are API data types.
- `ApiExceptionHandler` maps domain and validation exceptions to HTTP error responses.

Requests flow from the controller through the service to the repository/database; responses are mapped back to API data types. The application entry point is `MoviesRestApplication`.

## Technology stack 

- Java 25.
- Maven; Spring Boot 3.5.16.
- Spring MVC (`spring-boot-starter-web`), Spring Data JPA, and Jakarta Bean Validation.
- H2 database, using file storage for normal application runs.
- JUnit 5, Spring Boot Test, MockMvc, and Mockito through `spring-boot-starter-test`.
- Jackson, Tomcat, and Log4j versions are managed by Spring Boot, with version overrides declared in `pom.xml`.

Use the versions in `pom.xml` as the source of truth; do not duplicate or independently override managed versions without a compatibility or security reason.

## Project structure 

- `src/main/java/fi/timo/movies/MoviesRestApplication.java` — Spring Boot entry point.
- `src/main/java/fi/timo/movies/movie/controller/` — HTTP controllers and request routing.
- `src/main/java/fi/timo/movies/movie/domain/` — domain entities and API data objects, including request, response, and error records.
- `src/main/java/fi/timo/movies/movie/exceptions/` — feature exceptions and centralized API exception handling.
- `src/main/java/fi/timo/movies/movie/repository/` — Spring Data repositories and persistence queries.
- `src/main/java/fi/timo/movies/movie/service/` — business operations, mapping, and transaction boundaries.
- `src/main/resources/application.properties` — application and database settings.
- `src/test/java/fi/timo/movies/movie/controller/` — MVC/API tests.
- `src/test/java/fi/timo/movies/movie/repository/` — JPA repository tests.
- `data/` — local H2 database files; keep this directory's database files to retain local records.
- `pom.xml` — Maven dependencies, Java version, and build configuration.
- `README.md` — run instructions and API examples.
- `target/` — generated build output; do not edit or commit it.

## Build instructions (Essential)

Install Java 17 or newer and Maven 3.9 or newer. From the project root:

mvn clean verify

To package without running verification, use `mvn clean package`. To run the service locally, use `mvn spring-boot:run`; it listens on port 8080 by default. Maven Wrapper scripts are not present in this repository.

## Testing (Essential)

- Run all tests with `mvn test`; use `mvn clean verify` for a clean build plus tests.
- `MovieControllerTest` is an MVC slice test using MockMvc and a mocked `MovieService`. Add API status, headers, response-body, and request-validation coverage here.
- `MovieRepositoryTest` is a JPA slice test. Add persistence and entity mapping coverage here.
- There is no separate integration-test profile or configured security scanner/test suite. Do not describe an unconfigured scanner as part of routine validation.
- For behavior changes, run the focused relevant test when practical, then run the full suite before finishing.

## Coding conventions (Essential)

- Keep Java code under `fi.timo.movies`; put movie-specific code in `fi.timo.movies.movie`.
- Place every movie feature class in a responsibility-specific subpackage; do not add Java files directly to `fi.timo.movies.movie`.
- Mirror the production package layout under `src/test/java/fi/timo/movies/movie/`; place controller tests in `controller/` and repository tests in `repository/`.
- Keep `MoviesRestApplication` at `fi.timo.movies` so Spring component and entity scanning includes all feature subpackages.
- Follow the existing four-space indentation and Java naming conventions: `UpperCamelCase` for types, `lowerCamelCase` for members, and descriptive test names.
- Prefer constructor injection, focused classes, immutable request/response records, and Jakarta validation annotations at API boundaries.
- Keep HTTP concerns in the controller, business orchestration and transaction boundaries in the service, and persistence queries in the repository.
- Map between request/response types and entities explicitly; trim user-provided strings consistently with the existing service mapping.
- Preserve ordered genres and actors. Avoid exposing JPA entities directly as API responses.
- Match existing formatting. No formatter or static-analysis configuration is currently defined.

## Development workflow (Essential)

1. Read the relevant controller, service, entity, and tests before changing behavior.
2. Keep the change scoped to the movie API and its persistence model unless the request requires otherwise.
3. Add or update a focused MVC test for observable HTTP behavior and a repository test for persistence changes.
4. Run `mvn test`, then `mvn clean verify` for final validation.
5. Update `README.md` when endpoint contracts or run instructions change. Update this guide when project-wide conventions or tooling change.
6. Do not edit generated files under `target/`; retain local database files under `data/`.

## Dependencies (Important)

The application has no separate internal modules. `pom.xml` declares Spring Boot Web, Data JPA, Validation, H2 (runtime), and Spring Boot Test (test scope). Spring Boot's parent manages the transitive dependency versions except for explicit overrides in the Maven properties. Keep dependencies minimal and use the existing starters where possible.

## Configuration (Important)

`src/main/resources/application.properties` currently sets:

- `spring.application.name=MoviesRest`
- `spring.datasource.url=jdbc:h2:file:./data/movies;DB_CLOSE_ON_EXIT=FALSE`
- H2 username `sa` and an empty local password
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.open-in-view=false`

The database path is relative to the process working directory. Spring Boot's standard externalized configuration can override properties, for example with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `SPRING_JPA_HIBERNATE_DDL_AUTO`. There are no project-specific environment variables or profiles currently defined. The default HTTP port is Spring Boot's 8080.

## Database (Important)

`Movie` maps to the `movies` table. Genres and actors are stored as ordered element collections in `movie_genres` and `movie_actors`; the director is embedded in the movie row. The schema is currently managed by Hibernate with `ddl-auto=update`; no migration tool or migration scripts are configured.

The normal datasource is the local file-backed H2 database at `./data/movies`. Repository tests use Spring's JPA test slice and its test database configuration. Preserve collection ordering and existing column/table mappings when changing the entity. For production schema evolution, do not assume `ddl-auto=update` is a substitute for reviewed, versioned migrations.

## Security (Important)

There is currently no authentication or authorization configuration. The API accepts unauthenticated requests; do not claim that endpoints are protected. The default H2 credentials and file-backed database are local-development settings, not production secret management. Do not add credentials, tokens, or other secrets to source files or logs. If deployment or access-control requirements change, establish the security model explicitly before exposing the service.

## Error handling (Important)

`ApiExceptionHandler` returns JSON errors shaped as `{"message": "...", "details": [...]}`:

- Missing movie: HTTP 404 with the `MovieNotFoundException` message.
- Invalid import: HTTP 400 with a specific message and an empty details list.
- Bean/method validation failure: HTTP 400 with message `Request validation failed.` and field or validation details.

Use focused exceptions and explicit exception-handler mappings for expected API failures. Keep validation errors consistent with this response shape; do not return success-shaped fallbacks or leak internal exception details.

## API conventions (Important)

All movie endpoints are rooted at `/api/movies`:

- `GET /api/movies` lists records; `GET /api/movies/{id}` retrieves one.
- `GET /api/movies/search?query={text}` searches movie fields using case-insensitive partial matches; missing or blank queries are rejected with HTTP 400.
- `GET /api/movies/summary` lists only each movie's genres, year, and name.
- `POST /api/movies` creates one and returns 201 with a `Location` header.
- `POST /api/movies/import` accepts a non-empty JSON array, validates every item, appends the records, and returns 201. Invalid entries reject the import; do not make imports partially successful.
- `PUT /api/movies/{id}` replaces the supplied movie fields.
- `DELETE /api/movies/{id}` deletes a record and returns 204.

Request validation requires a non-blank name and synopsis, a year of at least 1888, at least one non-blank genre and actor, a director, a non-negative age limit, and a rating from 0 through 5. Successful response bodies include the generated movie `id`. Treat changes to these routes, status codes, validation rules, or JSON fields as API contract changes and update tests and `README.md`.

## Common pitfalls (Important)

- `data/` is persistent and the database URL is relative to the current working directory; deleting or moving the H2 files can lose or hide local records.
- Hibernate schema updates are automatic in the current configuration, but there are no versioned migrations.
- Import validation must cover the entire list before persistence; preserve the all-or-nothing transactional behavior.
- `PUT` replaces all movie fields rather than applying a partial update.
- Genre and actor list order is persisted and observable.
- `open-in-view` is disabled; map entities to response types while the service transaction is active rather than relying on lazy loading in the web layer.
- MVC controller tests mock the service, so they do not prove database behavior. Repository tests cover persistence separately.
- No security configuration, API versioning scheme, pagination, or production deployment profile is present; do not assume these capabilities exist.
