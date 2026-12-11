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
@Table(name = "research_reports")
public class ResearchReportEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @Column(name = "problem_statement_id")
    private UUID problemStatementId;

    @Column(name = "research_type", nullable = false, length = 48)
    private String researchType;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "report_json", columnDefinition = "TEXT")
    private String reportJson;

    @Column(name = "model_provider", length = 64)
    private String modelProvider;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_summary", columnDefinition = "TEXT")
    private String errorSummary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ResearchReportEntity() {}

    public ResearchReportEntity(
            UUID id,
            UUID opportunityId,
            UUID problemStatementId,
            String researchType,
            String status,
            String modelProvider
    ) {
        this.id = id;
        this.opportunityId = opportunityId;
        this.problemStatementId = problemStatementId;
        this.researchType = researchType;
        this.status = status;
        this.modelProvider = modelProvider;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getOpportunityId() { return opportunityId; }
    public UUID getProblemStatementId() { return problemStatementId; }
    public String getResearchType() { return researchType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReportJson() { return reportJson; }
    public void setReportJson(String reportJson) { this.reportJson = reportJson; }
    public String getModelProvider() { return modelProvider; }
    public void setModelProvider(String modelProvider) { this.modelProvider = modelProvider; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public String getErrorSummary() { return errorSummary; }
    public void setErrorSummary(String errorSummary) { this.errorSummary = errorSummary; }
    public Instant getCreatedAt() { return createdAt; }
}
