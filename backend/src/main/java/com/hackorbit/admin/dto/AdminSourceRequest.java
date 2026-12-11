package com.hackorbit.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminSourceRequest(
        @NotBlank String name,
        @NotBlank String baseUrl,
        @NotBlank String sourceType,
        @NotBlank String accessMethod,
        String termsUrl,
        Boolean enabled,
        String rateLimitPolicy,
        String healthStatus
) {}
