# Spring Boot Developer Toolkit

A small set of reusable backend components for Spring Boot services. I started this project to avoid rewriting the same response, error-handling, and request-tracing code across applications.

![Java](https://img.shields.io/badge/Java-17-blue) ![Spring_Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen) ![Build](https://github.com/gurman29/spring-boot-developer-toolkit/actions/workflows/build.yml/badge.svg) ![License](https://img.shields.io/badge/License-MIT-yellow.svg)

> **Status: early development — 0.1.0-SNAPSHOT.** The API can still change. This project is not published to Maven Central and is not yet a stable production release.

## Why I started it

A lot of backend services need the same basic pieces: a predictable API response, consistent error responses, validation messages, and a way to trace a request across logs. The aim here is to keep those pieces reusable and straightforward, without forcing an application to adopt a large framework.

## Modules

| Module | Responsibility |
| --- | --- |
| `toolkit-core` | API response model and toolkit exception types. |
| `toolkit-autoconfigure` | Spring Boot configuration, REST exception handling, and correlation-ID filtering/logging. |
| `toolkit-sample` | A small application showing how the toolkit behaves. |

## What is implemented

### API responses and exceptions

- `ApiResponse.success(message, data)` creates the standard success response.
- `ResourceNotFoundException` is mapped to HTTP `404`.
- `BadRequestException` is mapped to HTTP `400`.
- Bean validation failures are returned as HTTP `400` with field-level messages.
- An application can provide its own `@RestControllerAdvice` if it needs different exception handling.

### Correlation IDs and request logging

The auto-configured `CorrelationIdFilter`:

- Reads the `X-Correlation-ID` request header.
- Accepts values from 1 to 128 characters, using ASCII letters, digits, dots, underscores, or hyphens.
- Generates a UUID if the header is missing or invalid.
- Adds the resolved ID to the response header.
- Places the ID in SLF4J MDC under `correlationId` while the request is running.
- Logs the HTTP method, path, response status, and elapsed time.
- Restores the previous MDC value (or removes the key when none existed) in a `finally` block so request context does not leak across pooled threads.

Request bodies, query strings, authorization headers, and cookies are not logged.

Example:

```text
correlationId=client-request_123 method=GET path=/api/demo status=200 durationMs=12
```

## Run it locally

### Requirements

- JDK 17 or newer
- Maven 3.8 or newer

### Build and run tests

```bash
git clone https://github.com/gurman29/spring-boot-developer-toolkit.git
cd spring-boot-developer-toolkit
mvn clean verify
```

### Start the sample application

```bash
mvn -pl toolkit-sample -am spring-boot:run
```

The sample runs on port `8080`.

| Request | Expected result |
| --- | --- |
| `GET /api/demo` | Success response and correlation-ID header. |
| `GET /api/demo/101` | Successful sample resource response. |
| `GET /api/demo/999` | Standardized `404` response. |
| `POST /api/demo` with an empty name | Validation error response. |

## Use it from another local project

The modules are not on Maven Central yet. To install the current snapshot artifacts into your local Maven repository, run:

```bash
mvn clean install
```

The group ID is `io.github.gurman29` and the current version is `0.1.0-SNAPSHOT`. The auto-configuration artifact is `toolkit-autoconfigure`; it depends on `toolkit-core`.

## Next steps

- [x] API response and exception types
- [x] Spring Boot auto-configuration and exception handling
- [x] Correlation IDs and request summary logging
- [x] Java 17 GitHub Actions build
- [x] Add integration and edge-case tests for correlation-ID handling
- [ ] Document configuration and customization options
- [ ] Assess Redis-backed rate limiting as a separate module
- [ ] Review compatibility and publish a stable release

The unchecked items are planned work, not existing features.

## Contributing

If you find a bug or have an improvement, please open an issue first. For development setup and pull-request expectations, see [CONTRIBUTING.md](CONTRIBUTING.md).

## Maintainer

**Gurman Singh Bakshi** — [@gurman29](https://github.com/gurman29)

I maintain this project and am building it incrementally. Suggestions, bug reports, and focused contributions are welcome through [GitHub Issues](https://github.com/gurman29/spring-boot-developer-toolkit/issues).

## License

MIT. See [LICENSE](LICENSE).
