package com.hackorbit.admin.dto;

import java.util.UUID;

public record RunDiscoveryRequest(
        UUID sourceId,
        String jobType,
        String idempotencyKey,
        Boolean simulateFailure
) {}
