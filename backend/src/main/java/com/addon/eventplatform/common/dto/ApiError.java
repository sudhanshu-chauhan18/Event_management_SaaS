package com.addon.eventplatform.common.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Uniform JSON error body returned for every failed request, e.g.
 * { "timestamp": "...", "status": 404, "error": "Not Found",
 *   "message": "Event not found", "path": "/api/events/5",
 *   "fieldErrors": { "email": "must be a valid email" } }
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path, null);
    }

    public static ApiError of(int status, String error, String message, String path,
                              Map<String, String> fieldErrors) {
        return new ApiError(Instant.now(), status, error, message, path, fieldErrors);
    }
}
