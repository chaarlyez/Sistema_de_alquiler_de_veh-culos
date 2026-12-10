package com.vehiclerental.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Stable error shape returned by every failed request. {@code fields} is present only for
 * validation errors (field name -> message); it is null otherwise.
 */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fields) {
}
