# Spring Boot Developer Toolkit

Reusable backend components for Spring Boot applications. Targets Java 17 and Spring Boot 4.2.1.

> **Status:** early development (0.1.0-SNAPSHOT). APIs may change before a stable release.

## Modules
- **toolkit-core** — API success/error models and toolkit exceptions.
- **toolkit-autoconfigure** — Spring Boot auto-configuration, REST exception handling, and request correlation IDs.
- **toolkit-sample** — runnable demonstration application.

## Features

### Consistent API responses
Use `ApiResponse.success(message, data)` to return a predictable success envelope.

### Global exception handling
The auto-configured `ToolkitExceptionHandler` maps:
- `ResourceNotFoundException` to HTTP 404.
- `BadRequestException` to HTTP 400.
- Bean validation failures to HTTP 400 with a field-to-message map.

Applications can define their own `@RestControllerAdvice` handlers when they need different behavior.

### Request logging and correlation IDs
The auto-configured `CorrelationIdFilter`:
- Reads the `X-Correlation-ID` request header.
- Accepts only 1-128 ASCII letters, digits, dots, underscores or hyphens.
- Generates a UUID when the header is missing or invalid.
- Returns the resolved ID in the `X-Correlation-ID` response header.
- Places the ID in SLF4J MDC under `correlationId` while the request is processed.
- Logs method, path, response status and elapsed milliseconds.
- Removes the MDC value in a `finally` block to prevent thread-pool leakage.

The filter intentionally does not log request bodies, query strings, authorization headers or cookies.

Example log event:
```text
correlationId=client-request_123 method=GET path=/api/demo status=200 durationMs=12
```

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
- `GET http://localhost:8080/api/demo` — success envelope and correlation ID header.
- `GET http://localhost:8080/api/demo/101` — success envelope.
- `GET http://localhost:8080/api/demo/999` — standardized 404 error.
- `POST http://localhost:8080/api/demo` with `{"name":""}` — validation error.

## Local dependency use
This is a multi-module source project; Maven Central publication is not configured yet. Run `mvn install` before consuming the snapshot modules from another local project.

## Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md). Please open an issue before large changes.

## License
MIT. See [LICENSE](LICENSE).
