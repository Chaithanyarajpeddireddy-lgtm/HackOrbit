package com.hackorbit.research;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "research_jobs")
public class ResearchJobEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @Column(name = "report_id")
    private UUID reportId;

    @Column(name = "requested_by_user_id")
    private UUID requestedByUserId;

    @Column(name = "job_type", nullable = false, length = 48)
    private String jobType;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ResearchJobEntity() {}

    public ResearchJobEntity(
            UUID id,
            UUID opportunityId,
            UUID reportId,
            UUID requestedByUserId,
            String jobType,
            String status
    ) {
        this.id = id;
        this.opportunityId = opportunityId;
        this.reportId = reportId;
        this.requestedByUserId = requestedByUserId;
        this.jobType = jobType;
        this.status = status;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getOpportunityId() { return opportunityId; }
    public UUID getReportId() { return reportId; }
    public void setReportId(UUID reportId) { this.reportId = reportId; }
    public UUID getRequestedByUserId() { return requestedByUserId; }
    public String getJobType() { return jobType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Instant getCreatedAt() { return createdAt; }
}
