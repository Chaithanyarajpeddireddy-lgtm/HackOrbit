package com.hackorbit.opportunities.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "saved_opportunities")
public class SavedOpportunityEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private OpportunityEntity opportunity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SavedOpportunityEntity() {}

    public SavedOpportunityEntity(UUID id, UUID userId, OpportunityEntity opportunity) {
        this.id = id;
        this.userId = userId;
        this.opportunity = opportunity;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public OpportunityEntity getOpportunity() { return opportunity; }
    public Instant getCreatedAt() { return createdAt; }
}
