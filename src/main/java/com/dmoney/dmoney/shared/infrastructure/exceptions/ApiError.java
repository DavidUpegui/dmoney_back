package com.dmoney.dmoney.shared.infrastructure.exceptions;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

public record ApiError(
        int status,
        String error,
        String message,
        Instant timestamp,
        Map<String, Object> details
) {

    public static ApiError of(HttpStatus status, String message) {
        return of(status, message, null);
    }

    public static ApiError of(HttpStatus status, String message, Map<String, Object> details) {
        return new ApiError(
                status.value(),
                status.getReasonPhrase(),
                message,
                Instant.now(),
                details
        );
    }
}
