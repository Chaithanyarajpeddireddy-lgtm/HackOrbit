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
@Table(name = "project_lab_task_updates")
public class ProjectLabTaskUpdateEntity {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "roadmap_task_id", nullable = false)
    private UUID roadmapTaskId;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ProjectLabTaskUpdateEntity() {}

    public ProjectLabTaskUpdateEntity(UUID id, UUID sessionId, UUID roadmapTaskId, String status, String notes) {
        this.id = id;
        this.sessionId = sessionId;
        this.roadmapTaskId = roadmapTaskId;
        this.status = status;
        this.notes = notes;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getSessionId() { return sessionId; }
    public UUID getRoadmapTaskId() { return roadmapTaskId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getUpdatedAt() { return updatedAt; }
}
