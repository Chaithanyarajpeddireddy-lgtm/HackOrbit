package com.hackorbit.projectlab;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "project_lab_messages")
public class ProjectLabMessageEntity {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(nullable = false, length = 24)
    private String role;

    @Column(name = "current_stage_code", length = 4)
    private String currentStageCode;

    @Column(name = "task_id")
    private UUID taskId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "response_json", columnDefinition = "TEXT")
    private String responseJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProjectLabMessageEntity() {}

    public ProjectLabMessageEntity(
            UUID id, UUID sessionId, String role, String currentStageCode,
            UUID taskId, String message, String responseJson
    ) {
        this.id = id;
        this.sessionId = sessionId;
        this.role = role;
        this.currentStageCode = currentStageCode;
        this.taskId = taskId;
        this.message = message;
        this.responseJson = responseJson;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getSessionId() { return sessionId; }
    public String getRole() { return role; }
    public String getCurrentStageCode() { return currentStageCode; }
    public UUID getTaskId() { return taskId; }
    public String getMessage() { return message; }
    public String getResponseJson() { return responseJson; }
    public Instant getCreatedAt() { return createdAt; }
}
