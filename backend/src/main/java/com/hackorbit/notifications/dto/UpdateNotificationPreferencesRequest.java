package com.hackorbit.notifications.dto;

public record UpdateNotificationPreferencesRequest(
        Boolean emailEnabled,
        Boolean inAppEnabled,
        Boolean deadlineAlerts,
        Boolean matchAlerts,
        Boolean applicationAlerts
) {}
