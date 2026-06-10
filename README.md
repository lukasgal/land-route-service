# Land Route Service

Production-style Spring Boot service that calculates the shortest land route between two countries using CCA3 country codes and border data from `countries.json`.

## Architecture

The application uses a clean layered structure:

`Controller -> Service -> Repository -> CountryDataLoader`

The repository builds an immutable in-memory graph at startup from the configured country data source. Country borders are treated as reciprocal land crossings, so the graph is built as undirected even if the input data contains an asymmetric border entry. Business routing logic depends only on the repository, so future file or remote data loaders can be added without changing the BFS algorithm.

## Build

Prerequisite: JDK 21. Make sure `JAVA_HOME` points to a JDK 21 installation before running Maven.

The main verification command is:

```bash
./mvnw clean verify
```

On Windows:

```powershell
.\mvnw.cmd clean verify
```

This compiles the application, runs unit tests, runs integration tests, packages the executable Spring Boot JAR, generates a JaCoCo report, and enforces Checkstyle and SpotBugs quality gates.

The packaged application JAR is generated under:

```text
target/*.jar
```

## Quality Gates

`clean verify` runs:

- Unit tests with Maven Surefire
- Integration tests with Maven Failsafe
- JaCoCo coverage report
- Checkstyle
- SpotBugs

Generated reports are available under `target/`, including:

- `target/site/jacoco/index.html`
- `target/checkstyle-result.xml`
- `target/spotbugsXml.xml`

## Docker Image

Build the executable JAR first:

```bash
./mvnw clean verify
```

On Windows:

```powershell
.\mvnw.cmd clean verify
```

Then build the Docker image from the generated JAR:

```bash
docker build -t land-route-service .
```

Run the container:

```bash
docker run --rm -p 8080:8080 land-route-service
```

## Run

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Example Request

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Example response:

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

## Swagger

Swagger UI is available at:

`http://localhost:8080/swagger-ui.html`

or:

`http://localhost:8080/swagger-ui/index.html`

## Actuator

Enabled endpoints:

`http://localhost:8080/actuator/health`

`http://localhost:8080/actuator/info`

`http://localhost:8080/actuator/metrics`

`http://localhost:8080/actuator/prometheus`

The application keeps observability intentionally lightweight:

- structured logs for route requests, successful routes, rejected requests, and missing routes
- Spring Boot Actuator health and metrics endpoints
- Prometheus scrape endpoint through Micrometer
- `@Observed` timing around route calculation, exposed under the observation name `routing.find.route`

## Configuration

Default country data configuration:

```yaml
countries:
  source: classpath:countries.json
```

The active data source is controlled by `countries.source`. The app is not runtime-dependent on GitHub because the bundled classpath data is used by default.

## CI

GitHub Actions is configured in `.github/workflows/ci.yml`.

The workflow runs on `push` and `pull_request` for `main` and `master`. It uses Ubuntu latest, sets up Eclipse Temurin Java 21, validates the Maven wrapper, runs `./mvnw --batch-mode --update-snapshots clean verify`, verifies that `target/*.jar` exists, uploads the JAR as a build artifact, and builds the Docker image with:

```bash
docker build -t land-route-service .
```
