package com.hackorbit.admin.dto;

public record DiscoveryStatsDto(
        long totalJobs,
        long succeededJobs,
        long failedJobs,
        long activeJobs,
        long totalRecordsFound,
        long totalRecordsCreated,
        long totalRecordsUpdated,
        long pendingReviewItems,
        long enabledSources
) {}
