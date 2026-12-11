package com.hackorbit.opportunities.dto;

import java.util.UUID;

public record LinkedOrganizationDto(
        UUID id,
        String name,
        String website,
        String description,
        String industry,
        String relationshipType,
        String profileStatus
) {}
