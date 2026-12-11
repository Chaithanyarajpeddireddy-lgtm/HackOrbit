package com.hackorbit.admin.dto;

import com.hackorbit.research.ResearchJobEntity;
import java.time.Instant;
import java.util.UUID;

public record AdminResearchJobDto(
        UUID id,
        UUID opportunityId,
        UUID reportId,
        UUID requestedByUserId,
        String jobType,
        String status,
        Instant startedAt,
        Instant completedAt,
        String errorMessage,
        Instant createdAt
) {
    public static AdminResearchJobDto from(ResearchJobEntity e) {
        return new AdminResearchJobDto(
                e.getId(),
                e.getOpportunityId(),
                e.getReportId(),
                e.getRequestedByUserId(),
                e.getJobType(),
                e.getStatus(),
                e.getStartedAt(),
                e.getCompletedAt(),
                e.getErrorMessage(),
                e.getCreatedAt()
        );
    }
}
