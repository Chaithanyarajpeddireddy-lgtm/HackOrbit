package com.hackorbit.opportunities.dto;

import java.time.Instant;
import java.util.UUID;

public record ProblemStatementDto(
        UUID id,
        UUID opportunityId,
        String title,
        String officialDescription,
        String normalizedDescription,
        String category,
        String trackName,
        String sourceUrl,
        String verificationStatus,
        Instant createdAt,
        Instant updatedAt
) {}
