package com.hackorbit.notifications.dto;

import com.hackorbit.notifications.NotificationEntity;
import com.hackorbit.notifications.NotificationType;
import java.time.Instant;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID userId,
        UUID opportunityId,
        String title,
        String message,
        NotificationType notificationType,
        boolean read,
        Instant readAt,
        Instant createdAt
) {
    public static NotificationDto from(NotificationEntity e) {
        return new NotificationDto(
                e.getId(),
                e.getUserId(),
                e.getOpportunityId(),
                e.getTitle(),
                e.getMessage(),
                e.getNotificationType(),
                e.getReadAt() != null,
                e.getReadAt(),
                e.getCreatedAt()
        );
    }
}
