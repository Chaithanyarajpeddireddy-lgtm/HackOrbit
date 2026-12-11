package com.hackorbit.opportunities.dto;

import com.hackorbit.opportunities.model.EventStatus;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.model.ParticipationMode;
import com.hackorbit.opportunities.model.RegistrationStatus;
import com.hackorbit.opportunities.model.VerificationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OpportunitySummaryDto(
        UUID id,
        OpportunityType eventType,
        String title,
        String description,
        String category,
        String officialUrl,
        String registrationUrl,
        EventStatus eventStatus,
        RegistrationStatus registrationStatus,
        ParticipationMode participationMode,
        String countryCode,
        String countryName,
        String city,
        Double latitude,
        Double longitude,
        boolean coordinatesVerified,
        Instant registrationDeadline,
        Instant eventStart,
        Instant eventEnd,
        BigDecimal prizeAmount,
        String prizeCurrency,
        Instant lastVerifiedAt,
        VerificationStatus verificationStatus
) {}
