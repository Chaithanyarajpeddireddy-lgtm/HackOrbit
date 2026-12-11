package com.hackorbit.opportunities.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_change_history")
public class EventChangeHistoryEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @Column(name = "field_name", nullable = false, length = 100)
    private String fieldName;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "source_url", length = 512)
    private String sourceUrl;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    protected EventChangeHistoryEntity() {}

    public EventChangeHistoryEntity(
            UUID id,
            UUID opportunityId,
            String fieldName,
            String oldValue,
            String newValue,
            String sourceUrl,
            Instant changedAt
    ) {
        this.id = id;
        this.opportunityId = opportunityId;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.sourceUrl = sourceUrl;
        this.changedAt = changedAt;
    }

    public UUID getId() { return id; }
    public UUID getOpportunityId() { return opportunityId; }
    public String getFieldName() { return fieldName; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public String getSourceUrl() { return sourceUrl; }
    public Instant getChangedAt() { return changedAt; }
}
