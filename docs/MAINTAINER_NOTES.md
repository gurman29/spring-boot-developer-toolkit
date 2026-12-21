# Maintainer Notes

These notes describe the current implementation so I can review changes and explain the decisions behind them. They are not a claim that every design choice is final.

## Request flow

1. A request enters the servlet filter chain.
2. `CorrelationIdFilter` reads `X-Correlation-ID`.
3. The filter accepts the value only if it matches the safe character and length rule. Otherwise, it generates a UUID.
4. The resolved ID is placed in SLF4J MDC and copied to the response header.
5. The remaining filter chain runs. Application log statements can include the MDC value through the logging pattern.
6. In a `finally` block, the filter logs method, request URI, HTTP status, and elapsed time.
7. The filter restores the MDC value that existed before the request. If there was no previous value, it removes the key. This matters because servlet containers reuse threads.

## Why validate the incoming ID?

The header is supplied by a caller and should not be trusted as-is. Restricting it to a short allowlist avoids control characters and excessively long values entering log context. A missing or rejected value is replaced with a UUID so every request still has an ID.

## Exception handling flow

- `ResourceNotFoundException` is mapped to HTTP 404.
- `BadRequestException` is mapped to HTTP 400.
- `MethodArgumentNotValidException` is mapped to HTTP 400 and field-level validation messages are collected into a map.
- The response body is built as an `ApiError` with timestamp, status, reason, message, request path, and validation errors.

An application that needs a different policy can define its own `@RestControllerAdvice`. Before using this library in a production service, verify the advice ordering and how it interacts with application-specific handlers.

## Tests to understand

`ToolkitAutoConfigurationIntegrationTest` starts a minimal Spring Boot test application and exercises the auto-configuration through MockMvc. It checks not-found and bad-request mappings, validation output, incoming correlation-ID propagation, invalid-ID replacement, and MDC cleanup/restoration.

## Verify locally

Use JDK 17 and Maven 3.8 or newer:

```bash
mvn clean verify
```

To run the sample:

```bash
mvn -pl toolkit-sample -am spring-boot:run
```

## Current limitations

- The project is still `0.1.0-SNAPSHOT`; public APIs may change.
- Artifacts are not published to Maven Central.
- The toolkit currently targets servlet-based Spring MVC applications. It is not a WebFlux implementation.
- The correlation ID is for request tracing, not authentication or authorization.
- Rate limiting, JWT support, and Redis integration are not implemented.

## Maintainer

Gurman Singh Bakshi — [@gurman29](https://github.com/gurman29)
