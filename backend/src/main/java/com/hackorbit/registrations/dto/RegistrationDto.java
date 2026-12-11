package com.hackorbit.registrations.dto;

import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.registrations.ApplicationStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RegistrationDto(
        UUID id,
        UUID userId,
        ApplicationStatus status,
        String teamName,
        String notes,
        Instant submittedAt,
        Instant reviewedAt,
        Instant updatedAt,
        OpportunitySummaryDto opportunity,
        List<RegistrationDocumentDto> documents
) {}
