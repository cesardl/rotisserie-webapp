# Pollería

[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=org.sanmarcux.polleria&metric=alert_status)](https://sonarcloud.io/dashboard?id=org.sanmarcux.polleria)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=org.sanmarcux.polleria&metric=coverage)](https://sonarcloud.io/component_measures?id=org.sanmarcux.polleria&metric=coverage)

Digital platform for a Peruvian pollería, the restaurant of the *pollo a la brasa*:

- **Visitors** browse the menu, with the sizes and prices of each product.
- **Customers** register, build an order, send it and follow its status. They can reject it before paying, and review their
  past orders and their own data.
- **The administrator** starts on a dashboard with six charts of the orders. They take each order from received to paid, or
  reject it, maintain categories, products, options and prices, and hide what is not on sale.

It replaces an academic App Engine application, which stays in the Git history up to commit `ccad2a0`.

**Stack:** Java 21, Spring Boot 4.2.1 (Web MVC, Data JPA, Security, Validation), PostgreSQL 18, Flyway, and pages in
HTML, CSS and JavaScript modules with Bootstrap 5 and Chart.js. There is no Node tooling: Maven builds everything.

## Run it

You need JDK 21, Maven 3.6.3 or later, and Docker running.

1. Copy the settings file and fill in the empty values. Git ignores `.env`.

   ```powershell
   Copy-Item .env.example .env
   ```

2. Start the application. The first time, this also creates the database, its tables, a sample menu and the administrator.

   ```powershell
   mvn spring-boot:run
   ```

3. Open <http://localhost:8286>. Sign in as the administrator with the email and password from `.env`, or create a
   customer account on the page.

The database runs in the container `polleria-postgres` and keeps running after the application stops. `docker compose stop`
stops it. `docker compose down -v` deletes it with all its data.

### In Docker

The same application, packaged and in a container, with the same database:

```powershell
mvn package
docker compose --profile app up -d --build --wait
```

It uses the port of `mvn spring-boot:run`, so stop one before starting the other: `docker compose stop app`. It does not
start by itself after a reboot; the second command starts it again.

### From other devices

Port 8286 only accepts connections from this computer. Other devices in the Tailscale network open
<https://rotisserie.lab.cesardl.dev>. HTTPS comes from the Nginx gateway, kept outside this repository, which expects the
application on that port, whichever way it runs.

## Test

```powershell
mvn test
```

The tests start their own PostgreSQL with Testcontainers, so Docker must be running. They do not use the development
database. To run one class or one method:

```powershell
mvn test "-Dtest=OrderTest"
mvn test "-Dtest=OrderTest#calculatesTheSubtotalsAndTheTotal"
```

GitHub Actions ([build.yml](.github/workflows/build.yml)) does the same on every pull request and every push to `main`,
and then starts the packaged application on an empty database. The code and the test coverage then go to
[SonarQube Cloud](https://sonarcloud.io/project/overview?id=org.sanmarcux.polleria), if the repository has the secret
`SONAR_TOKEN`. The settings are the `sonar.*` properties in `pom.xml`.

## Package

```powershell
mvn package
java -jar target/polleria.jar
```

The JAR starts no containers and loads no sample menu. It needs the database settings below.

## Configuration

Everything that changes between environments is an environment variable. In development, `.env` provides them.

| Variable | Used by | Meaning |
|---|---|---|
| `POLLERIA_DB_PASSWORD` | development | Password of the local database. Fixed when its container is first created. |
| `SPRING_DATASOURCE_URL` | the JAR | For example `jdbc:postgresql://host:5432/polleria`. |
| `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | the JAR | A user that can create tables in that database. |
| `POLLERIA_ADMIN_EMAIL`, `POLLERIA_ADMIN_PASSWORD` | first start | Create the administrator, with 12 characters or more. No effect once there is one. |
| `SERVER_PORT` | the JAR, optional | 8080 by default. |
| `SERVER_FORWARD_HEADERS_STRATEGY` | the JAR behind a proxy | `native` when a proxy handles HTTPS, so that cookies are marked as secure and links start with `https://`. Development and the container already have it. |

Serve it over HTTPS outside your computer: passwords and the session cookie travel with the requests.

## Database changes

Flyway applies the scripts in `src/main/resources/db/migration` when the application starts. To change the schema, add the
next `V<number>__<description>.sql`. Never edit one that has already run somewhere: Flyway refuses to start when a
script has changed. More in [docs/database.md](docs/database.md).

## Documentation

- [Architecture](docs/architecture.md): modules, rules between them, security and pages
- [Database](docs/database.md): tables, constraints, migrations and what became of the old schema
- [API](docs/api.md): sessions and errors. The endpoints are at <http://localhost:8286/swagger-ui/index.html>
- [Postman](docs/postman.md): every request, ready to import and try
- [Decisions](docs/adr/): why it is built this way
