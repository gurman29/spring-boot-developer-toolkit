package io.github.gurman29.toolkit.core.response;
import java.time.Instant;
/** A consistent success envelope for REST API responses. */
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }
}