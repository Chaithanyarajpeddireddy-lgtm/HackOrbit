package com.hackorbit.notifications;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class NotificationEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "opportunity_id")
    private UUID opportunityId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 48)
    private NotificationType notificationType;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected NotificationEntity() {}

    public NotificationEntity(
            UUID id,
            UUID userId,
            UUID opportunityId,
            String title,
            String message,
            NotificationType notificationType
    ) {
        this.id = id;
        this.userId = userId;
        this.opportunityId = opportunityId;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getOpportunityId() { return opportunityId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public NotificationType getNotificationType() { return notificationType; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
    public Instant getCreatedAt() { return createdAt; }
}
