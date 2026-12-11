package com.hackorbit.opportunities.dto;

import java.util.UUID;

public record LinkedPersonDto(
        UUID id,
        String name,
        String professionalTitle,
        String biography,
        String organizationName,
        String publicProfileUrl,
        String eventRole
) {}
