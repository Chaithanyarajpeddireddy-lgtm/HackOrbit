package com.hackorbit.admin.dto;

import com.hackorbit.opportunities.model.EventStatus;
import com.hackorbit.opportunities.model.ParticipationMode;
import com.hackorbit.opportunities.model.RegistrationStatus;
import com.hackorbit.opportunities.model.VerificationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record PatchAdminOpportunityRequest(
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
        String venue,
        Double latitude,
        Double longitude,
        Boolean coordinatesVerified,
        Instant registrationStart,
        Instant registrationDeadline,
        Instant eventStart,
        Instant eventEnd,
        BigDecimal prizeAmount,
        String prizeCurrency,
        Map<String, Object> eligibility,
        Integer teamSizeMin,
        Integer teamSizeMax,
        List<String> judgingCriteria,
        List<String> requiredSkills,
        VerificationStatus verificationStatus
) {}
