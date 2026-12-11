package com.hackorbit.admin.dto;

import com.hackorbit.admin.DiscoveryJobEntity;
import java.time.Instant;
import java.util.UUID;

public record DiscoveryJobDto(
        UUID id,
        UUID sourceId,
        String jobType,
        String status,
        String idempotencyKey,
        Instant startedAt,
        Instant completedAt,
        int recordsFound,
        int recordsCreated,
        int recordsUpdated,
        String errorMessage,
        int retryCount,
        Instant createdAt
) {
    public static DiscoveryJobDto from(DiscoveryJobEntity e) {
        return new DiscoveryJobDto(
                e.getId(),
                e.getSourceId(),
                e.getJobType(),
                e.getStatus(),
                e.getIdempotencyKey(),
                e.getStartedAt(),
                e.getCompletedAt(),
                e.getRecordsFound(),
                e.getRecordsCreated(),
                e.getRecordsUpdated(),
                e.getErrorMessage(),
                e.getRetryCount(),
                e.getCreatedAt()
        );
    }
}
