package com.hackorbit.problems;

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
@Table(name = "problem_statements")
public class ProblemStatementEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "official_description", nullable = false, columnDefinition = "TEXT")
    private String officialDescription;

    @Column(name = "normalized_description", columnDefinition = "TEXT")
    private String normalizedDescription;

    @Column(length = 80)
    private String category;

    @Column(name = "track_name", length = 160)
    private String trackName;

    @Column(name = "source_url", length = 512)
    private String sourceUrl;

    @Column(name = "verification_status", nullable = false, length = 32)
    private String verificationStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ProblemStatementEntity() {}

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
    public UUID getOpportunityId() { return opportunityId; }
    public String getTitle() { return title; }
    public String getOfficialDescription() { return officialDescription; }
    public String getNormalizedDescription() { return normalizedDescription; }
    public String getCategory() { return category; }
    public String getTrackName() { return trackName; }
    public String getSourceUrl() { return sourceUrl; }
    public String getVerificationStatus() { return verificationStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
