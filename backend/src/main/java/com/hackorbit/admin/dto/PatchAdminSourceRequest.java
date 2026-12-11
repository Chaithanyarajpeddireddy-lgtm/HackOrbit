package com.hackorbit.admin.dto;

public record PatchAdminSourceRequest(
        String name,
        String baseUrl,
        String sourceType,
        String accessMethod,
        String termsUrl,
        Boolean enabled,
        String rateLimitPolicy,
        String healthStatus
) {}
