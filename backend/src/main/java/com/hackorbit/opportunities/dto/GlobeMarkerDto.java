package com.hackorbit.opportunities.dto;

import com.hackorbit.opportunities.model.EventStatus;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.model.ParticipationMode;
import com.hackorbit.opportunities.model.RegistrationStatus;
import java.util.UUID;

public record GlobeMarkerDto(
        UUID eventId,
        OpportunityType eventType,
        String title,
        Double latitude,
        Double longitude,
        ParticipationMode mode,
        String countryCode,
        EventStatus eventStatus,
        RegistrationStatus registrationStatus,
        String category
) {}
