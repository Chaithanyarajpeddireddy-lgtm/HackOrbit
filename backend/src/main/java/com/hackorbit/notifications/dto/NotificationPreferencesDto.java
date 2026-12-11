package com.hackorbit.notifications.dto;

import com.hackorbit.notifications.NotificationPreferencesEntity;
import java.time.Instant;

public record NotificationPreferencesDto(
        boolean emailEnabled,
        boolean inAppEnabled,
        boolean deadlineAlerts,
        boolean matchAlerts,
        boolean applicationAlerts,
        Instant updatedAt
) {
    public static NotificationPreferencesDto from(NotificationPreferencesEntity e) {
        return new NotificationPreferencesDto(
                e.isEmailEnabled(),
                e.isInAppEnabled(),
                e.isDeadlineAlerts(),
                e.isMatchAlerts(),
                e.isApplicationAlerts(),
                e.getUpdatedAt()
        );
    }

    public static NotificationPreferencesDto defaults() {
        return new NotificationPreferencesDto(true, true, true, true, true, null);
    }
}
