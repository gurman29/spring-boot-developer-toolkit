# Spring Boot Developer Toolkit

Reusable backend components for Spring Boot applications. Targets Java 17 and Spring Boot 4.2.1.

> **Status:** early development (0.1.0-SNAPSHOT). APIs may change before a stable release.

## Modules
- **toolkit-core** — API success/error models and toolkit exceptions.
- **toolkit-autoconfigure** — Spring Boot auto-configuration and REST exception handling.
- **toolkit-sample** — runnable demonstration application.

## Requirements
- JDK 17+
- Maven 3.8+

## Build and test
```bash
mvn clean verify
```

## Run the sample
```bash
mvn -pl toolkit-sample -am spring-boot:run
```

Try:
- `GET http://localhost:8080/api/demo` — success envelope.
- `GET http://localhost:8080/api/demo/101` — success envelope.
- `GET http://localhost:8080/api/demo/999` — standardized 404 error.
- `POST http://localhost:8080/api/demo` with `{"name":""}` — validation error.

## Local dependency use
This is a multi-module source project; Maven Central publication is not configured yet. Run `mvn install` before consuming the snapshot modules from another local project.

## Roadmap
1. Stabilize response and exception APIs; add MVC integration tests.
2. Add configurable validation and error customization.
3. Add request logging and correlation IDs.
4. Add opt-in security utilities.
5. Add rate limiting with clear storage/back-end boundaries.

## Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md). Please open an issue before large changes.

## License
MIT. See [LICENSE](LICENSE).
