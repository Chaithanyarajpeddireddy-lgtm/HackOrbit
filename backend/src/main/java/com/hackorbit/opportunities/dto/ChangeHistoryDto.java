package com.hackorbit.opportunities.dto;

import java.time.Instant;
import java.util.UUID;

public record ChangeHistoryDto(
        UUID id,
        String fieldName,
        String oldValue,
        String newValue,
        String sourceUrl,
        Instant changedAt
) {}
