package com.hackorbit.admin.dto;

import com.hackorbit.opportunities.model.SourceEntity;
import java.time.Instant;
import java.util.UUID;

public record AdminSourceDto(
        UUID id,
        String name,
        String baseUrl,
        String sourceType,
        String accessMethod,
        String termsUrl,
        boolean enabled,
        String rateLimitPolicy,
        String healthStatus,
        Instant lastCheckedAt,
        Instant lastSuccessAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static AdminSourceDto from(SourceEntity e) {
        return new AdminSourceDto(
                e.getId(),
                e.getName(),
                e.getBaseUrl(),
                e.getSourceType(),
                e.getAccessMethod(),
                e.getTermsUrl(),
                e.isEnabled(),
                e.getRateLimitPolicy(),
                e.getHealthStatus(),
                e.getLastCheckedAt(),
                e.getLastSuccessAt(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
