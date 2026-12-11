package com.hackorbit.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record SourceHealthDto(
        UUID id,
        String name,
        boolean enabled,
        String healthStatus,
        Instant lastCheckedAt,
        Instant lastSuccessAt,
        long totalJobsForSource,
        long failedJobsForSource
) {}
