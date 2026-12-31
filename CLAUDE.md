# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Digital platform for a pollería: public menu, customer orders and catalog administration. Java 21, Spring Boot 4.2,
PostgreSQL, Flyway, and static pages with Bootstrap 5 and JavaScript modules.

## Commands

Docker must be running for both the application and the tests.

```powershell
mvn spring-boot:run     # http://localhost:8286; needs .env (copy .env.example), starts compose.yaml, loads the sample menu
mvn test                # own PostgreSQL through Testcontainers
mvn test "-Dtest=OrderTest"
mvn test "-Dtest=OrderTest#calculatesTheSubtotalsAndTheTotal"
mvn package             # target/polleria.jar
docker compose --profile app up -d --build --wait   # that JAR in the container polleria-app, also on 8286
```

- Port 8286 is for `mvn spring-boot:run` or the container, not both at once. The Nginx gateway, kept outside this
  repository, serves it as https://rotisserie.lab.cesardl.dev, so changing the port means changing the gateway too.

- To see changes in `static/` without restarting: `mvn spring-boot:run "-Dspring-boot.run.addResources=true"`.
- Stop the application before running the tests: together they are much slower.
- CI (`.github/workflows/build.yml`) runs `mvn clean verify`, starts the container on an empty database and sends the
  analysis to SonarQube Cloud. Keep Automatic Analysis off there, or it rejects the one from CI.
- There is no linter. `node --check` finds JavaScript syntax errors, if Node is installed.

## Architecture

Read [docs/architecture.md](docs/architecture.md) first; [docs/database.md](docs/database.md), [docs/api.md](docs/api.md)
and `docs/adr/` have the rest. What matters most when changing code:

- Modules are `identity`, `customer`, `catalog` and `ordering`. One uses another only through its services and DTOs, in the
  direction ordering → catalog, customer → identity. Entities refer to other modules by id.
- `SecurityConfig` denies what it does not list. A new page or public endpoint must be added there.
- Login and logout are Spring Security filters, so they have no controller.
- `Principal.getName()` is the user id, not the email.
- Services throw `NotFoundException` or `ConflictException`; `ApiExceptionHandler` turns every error into problem details.
- Open Session in View is off: load what a DTO needs inside the service.
- Prices always come from the catalog, never from a request. Orders copy names and prices.
- `OrderStatus.canBecome` is the state machine of the orders, and `Order.changeTo` applies it. Do not check steps elsewhere.
- Days and hours are those of Peru on any clock: use `OrderService.PERU`, never the time zone of the JVM. CI runs in UTC.
- `/` depends on the role: `HomeController` opens the dashboard for the administrator, and the menu for the rest.
- The menu is deactivated, never deleted.

## Conventions

- Code, comments, documentation and commit messages (`feat:`, `chore:`…) are in English. Texts for users, including
  validation and error messages, are in Spanish, and address them as «tú».
- Schema changes are new `V<n>__*.sql` files. Hibernate validates the schema at startup, so entities must match.
- Pages cannot have inline scripts or styles: the Content Security Policy blocks them. Create elements with `el()` from
  `js/dom.js`, and call the API only through `js/api/api-client.js`.
- Integration tests use `@IntegrationTest`, `Accounts` for sessions, and `csrf()` from
  `org.sanmarcux.polleria.Csrf`, not the one from Spring Security. Tables are emptied before each test, so ids start at 1.
