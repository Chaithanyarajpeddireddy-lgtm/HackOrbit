package com.hackorbit.notifications;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreferencesEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    @Column(name = "in_app_enabled", nullable = false)
    private boolean inAppEnabled = true;

    @Column(name = "deadline_alerts", nullable = false)
    private boolean deadlineAlerts = true;

    @Column(name = "match_alerts", nullable = false)
    private boolean matchAlerts = true;

    @Column(name = "application_alerts", nullable = false)
    private boolean applicationAlerts = true;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected NotificationPreferencesEntity() {}

    public NotificationPreferencesEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; }
    public boolean isInAppEnabled() { return inAppEnabled; }
    public void setInAppEnabled(boolean inAppEnabled) { this.inAppEnabled = inAppEnabled; }
    public boolean isDeadlineAlerts() { return deadlineAlerts; }
    public void setDeadlineAlerts(boolean deadlineAlerts) { this.deadlineAlerts = deadlineAlerts; }
    public boolean isMatchAlerts() { return matchAlerts; }
    public void setMatchAlerts(boolean matchAlerts) { this.matchAlerts = matchAlerts; }
    public boolean isApplicationAlerts() { return applicationAlerts; }
    public void setApplicationAlerts(boolean applicationAlerts) { this.applicationAlerts = applicationAlerts; }
    public Instant getUpdatedAt() { return updatedAt; }
}
