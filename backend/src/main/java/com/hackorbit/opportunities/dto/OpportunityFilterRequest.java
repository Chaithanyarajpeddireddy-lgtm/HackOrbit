package com.hackorbit.opportunities.dto;

import com.hackorbit.opportunities.model.EventStatus;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.model.ParticipationMode;
import com.hackorbit.opportunities.model.RegistrationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OpportunityFilterRequest(
        String q,
        OpportunityType eventType,
        String country,
        String region,
        String location,
        ParticipationMode mode,
        String category,
        String skill,
        String eligibility,
        RegistrationStatus registrationStatus,
        EventStatus eventStatus,
        Instant from,
        Instant to,
        BigDecimal minPrize,
        BigDecimal maxPrize,
        UUID sourceId
) {
    public OpportunityFilterRequest withEventType(OpportunityType forcedType) {
        return new OpportunityFilterRequest(
                q, forcedType, country, region, location, mode, category, skill,
                eligibility, registrationStatus, eventStatus, from, to, minPrize, maxPrize, sourceId
        );
    }
}
