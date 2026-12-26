package com.smarthrms.common;

import java.time.Instant;
import java.util.Map;

public record ApiResponse<T>(boolean success, String message, T data, Map<String, String> errors, Instant timestamp) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data, Map.of(), Instant.now());
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, Map.of(), Instant.now());
    }

    public static ApiResponse<Void> fail(String message) {
        return new ApiResponse<>(false, message, null, Map.of(), Instant.now());
    }

    public static ApiResponse<Void> fail(String message, Map<String, String> errors) {
        return new ApiResponse<>(false, message, null, errors, Instant.now());
    }
}
