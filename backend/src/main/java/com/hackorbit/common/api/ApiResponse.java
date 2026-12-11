package com.hackorbit.common.api;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant timestamp
) {
    public static <T> ApiResponse<T> ok(T data) {
        return ok("OK", data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now().truncatedTo(ChronoUnit.SECONDS));
    }
}
