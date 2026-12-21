# Spring Boot Developer Toolkit

Reusable backend utilities for Spring Boot applications, with a focus on reducing repeated infrastructure code in small services.

![Java](https://img.shields.io/badge/Java-17-blue) ![Spring_Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen) ![Build](https://github.com/gurman29/spring-boot-developer-toolkit/actions/workflows/build.yml/badge.svg) ![License](https://img.shields.io/badge/License-MIT-yellow.svg)

> **Project status: early development — 0.1.0-SNAPSHOT.** Public APIs may change. This project is not yet published to Maven Central and should not be treated as a production-ready, stable release.

## Why this project?

Spring Boot services often repeat the same supporting code: API response envelopes, exception-to-HTTP mapping, validation error formatting, and request correlation. This toolkit collects those concerns into reusable modules so teams can start with consistent behavior and adapt it to their applications.

## Current capabilities

| Module | What it provides |
| --- | --- |
| `toolkit-core` | Standard success response model and toolkit exception types. |
| `toolkit-autoconfigure` | Spring Boot auto-configuration, REST exception handling, and correlation-ID request filtering/logging. |
| `toolkit-sample` | A small application demonstrating the toolkit. |

### API responses and errors

- `ApiResponse.success(message, data)` provides a consistent success envelope.
- `ResourceNotFoundException` maps to HTTP `404`.
- `BadRequestException` maps to HTTP `400`.
- Bean validation failures are returned as HTTP `400` with field-level messages.
- Applications can add their own `@RestControllerAdvice` when they need custom exception behavior.

### Request correlation and logging

The auto-configured `CorrelationIdFilter`:

- Reads `X-Correlation-ID` from the incoming request.
- Accepts IDs containing 1–128 ASCII letters, digits, dots, underscores, or hyphens.
- Generates a UUID when the incoming value is missing or invalid.
- Returns the resolved value in the response's `X-Correlation-ID` header.
- Adds the value to SLF4J MDC as `correlationId` while the request is processed.
- Logs the HTTP method, path, status, and elapsed time.
- Clears the MDC value in a `finally` block to avoid leaking context between pooled threads.

It intentionally does not log request bodies, query strings, authorization headers, or cookies.

Example log message:

```text
correlationId=client-request_123 method=GET path=/api/demo status=200 durationMs=12
```

## Quick start

### Requirements

- JDK 17 or newer
- Maven 3.8 or newer

### Build and test

```bash
git clone https://github.com/gurman29/spring-boot-developer-toolkit.git
cd spring-boot-developer-toolkit
mvn clean verify
```

### Run the sample application

```bash
mvn -pl toolkit-sample -am spring-boot:run
```

The sample starts on port `8080`. Try these endpoints:

| Request | Expected behavior |
| --- | --- |
| `GET /api/demo` | Successful response envelope and correlation-ID header. |
| `GET /api/demo/101` | Successful response for the sample resource. |
| `GET /api/demo/999` | Standardized `404` response. |
| `POST /api/demo` with an empty name | Validation error response. |

## Use from another local project

This repository is currently a multi-module source project; artifacts are not yet published to Maven Central. To install the snapshot modules into your local Maven repository, run:

```bash
mvn clean install
```

Then add the required module as a dependency using group ID `io.github.gurman29` and version `0.1.0-SNAPSHOT`. For example, the auto-configuration artifact is `toolkit-autoconfigure` and brings in `toolkit-core` transitively.

## Roadmap

- [x] Standard API response and toolkit exception types
- [x] Spring Boot auto-configuration and global exception handling
- [x] Request correlation IDs and structured request summary logging
- [x] Java 17 CI build workflow
- [ ] Expand integration and edge-case coverage
- [ ] Document configuration properties and customization examples
- [ ] Evaluate Redis-backed rate limiting as an optional module
- [ ] Publish a versioned release after API and compatibility review

Roadmap items are plans, not implemented features. Please check the repository and release notes for the current state.

## Contributing

Bug reports, focused improvements, tests, and documentation contributions are welcome. Please open an issue before making a large change. See [CONTRIBUTING.md](CONTRIBUTING.md) for the development and pull-request guidelines.

## License

Distributed under the MIT License. See [LICENSE](LICENSE).

## Maintainer

Created and maintained by [@gurman29](https://github.com/gurman29).

Questions or ideas? Open a [GitHub issue](https://github.com/gurman29/spring-boot-developer-toolkit/issues).
