package com.hackorbit.admin.dto;

import com.hackorbit.admin.AdminAuditLogEntity;
import java.time.Instant;
import java.util.UUID;

public record AdminAuditLogDto(
        UUID id,
        UUID adminUserId,
        String action,
        String targetType,
        String targetId,
        String details,
        Instant createdAt
) {
    public static AdminAuditLogDto from(AdminAuditLogEntity e) {
        return new AdminAuditLogDto(
                e.getId(),
                e.getAdminUserId(),
                e.getAction(),
                e.getTargetType(),
                e.getTargetId(),
                e.getDetails(),
                e.getCreatedAt()
        );
    }
}
