package com.hackorbit.admin.dto;

import java.util.List;

public record AdminDashboardDto(
        long totalUsers,
        long enabledUsers,
        long totalOpportunities,
        long totalRegistrations,
        long pendingRegistrations,
        long totalSources,
        long enabledSources,
        long pendingReviewItems,
        long totalDiscoveryJobs,
        long totalResearchJobs,
        List<AdminAuditLogDto> recentAuditLogs
) {}
