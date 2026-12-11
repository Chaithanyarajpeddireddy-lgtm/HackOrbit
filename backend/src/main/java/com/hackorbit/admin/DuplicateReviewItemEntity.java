package com.hackorbit.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "duplicate_review_queue")
public class DuplicateReviewItemEntity {

    @Id
    private UUID id;

    @Column(name = "source_id")
    private UUID sourceId;

    @Column(name = "candidate_title", nullable = false, length = 255)
    private String candidateTitle;

    @Column(name = "candidate_url", nullable = false, length = 512)
    private String candidateUrl;

    @Column(name = "candidate_payload_json", columnDefinition = "TEXT")
    private String candidatePayloadJson;

    @Column(name = "matched_opportunity_id")
    private UUID matchedOpportunityId;

    @Column(name = "similarity_score", nullable = false)
    private double similarityScore;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected DuplicateReviewItemEntity() {}

    public DuplicateReviewItemEntity(
            UUID id,
            UUID sourceId,
            String candidateTitle,
            String candidateUrl,
            String candidatePayloadJson,
            UUID matchedOpportunityId,
            double similarityScore,
            String status
    ) {
        this.id = id;
        this.sourceId = sourceId;
        this.candidateTitle = candidateTitle;
        this.candidateUrl = candidateUrl;
        this.candidatePayloadJson = candidatePayloadJson;
        this.matchedOpportunityId = matchedOpportunityId;
        this.similarityScore = similarityScore;
        this.status = status;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getSourceId() { return sourceId; }
    public String getCandidateTitle() { return candidateTitle; }
    public String getCandidateUrl() { return candidateUrl; }
    public String getCandidatePayloadJson() { return candidatePayloadJson; }
    public UUID getMatchedOpportunityId() { return matchedOpportunityId; }
    public void setMatchedOpportunityId(UUID matchedOpportunityId) { this.matchedOpportunityId = matchedOpportunityId; }
    public double getSimilarityScore() { return similarityScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(UUID reviewedBy) { this.reviewedBy = reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
