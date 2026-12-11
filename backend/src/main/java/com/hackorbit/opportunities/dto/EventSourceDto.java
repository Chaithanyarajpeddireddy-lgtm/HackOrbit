package com.hackorbit.opportunities.dto;

import java.time.Instant;
import java.util.UUID;

public record EventSourceDto(
        UUID id,
        UUID sourceId,
        String sourceName,
        String sourceType,
        String sourceUrl,
        String externalEventId,
        Instant firstSeenAt,
        Instant lastSeenAt,
        Instant extractedAt,
        double sourceConfidence,
        boolean officialSource
) {}
