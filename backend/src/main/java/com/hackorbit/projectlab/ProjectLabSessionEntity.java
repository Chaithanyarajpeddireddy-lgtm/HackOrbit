package com.hackorbit.projectlab;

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
@Table(name = "project_lab_sessions")
public class ProjectLabSessionEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "roadmap_id", nullable = false)
    private UUID roadmapId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "target_deadline")
    private Instant targetDeadline;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ProjectLabSessionEntity() {}

    public ProjectLabSessionEntity(UUID id, UUID userId, UUID roadmapId, String title, String status, Instant targetDeadline) {
        this.id = id;
        this.userId = userId;
        this.roadmapId = roadmapId;
        this.title = title;
        this.status = status;
        this.targetDeadline = targetDeadline;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getRoadmapId() { return roadmapId; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public Instant getTargetDeadline() { return targetDeadline; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
