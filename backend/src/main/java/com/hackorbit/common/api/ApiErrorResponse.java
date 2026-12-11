package com.hackorbit.common.api;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public record ApiErrorResponse(
        boolean success,
        String message,
        ErrorCode errorCode,
        List<String> details,
        Instant timestamp
) {
    public static ApiErrorResponse of(ErrorCode errorCode, String message, List<String> details) {
        return new ApiErrorResponse(
                false,
                message,
                errorCode,
                details == null ? List.of() : List.copyOf(details),
                Instant.now().truncatedTo(ChronoUnit.SECONDS)
        );
    }
}
