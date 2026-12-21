package io.github.gurman29.toolkit.core.response;
import java.time.Instant;
import java.util.Map;
/** Stable error representation returned by the toolkit exception handler. */
public record ApiError(Instant timestamp, int status, String error, String message, String path,
                       Map<String, String> validationErrors) { }