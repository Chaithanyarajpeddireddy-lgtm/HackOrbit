package com.hackorbit.opportunities.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_sources")
public class EventSourceEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private SourceEntity source;

    @Column(name = "source_url", nullable = false, length = 512)
    private String sourceUrl;

    @Column(name = "external_event_id", nullable = false, length = 255)
    private String externalEventId;

    @Column(name = "first_seen_at", nullable = false)
    private Instant firstSeenAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    @Column(name = "extracted_at", nullable = false)
    private Instant extractedAt;

    @Column(name = "source_confidence", nullable = false)
    private double sourceConfidence;

    @Column(name = "is_official_source", nullable = false)
    private boolean officialSource;

    protected EventSourceEntity() {}

    public EventSourceEntity(
            UUID id,
            UUID opportunityId,
            SourceEntity source,
            String sourceUrl,
            String externalEventId,
            Instant firstSeenAt,
            Instant lastSeenAt,
            Instant extractedAt,
            double sourceConfidence,
            boolean officialSource
    ) {
        this.id = id;
        this.opportunityId = opportunityId;
        this.source = source;
        this.sourceUrl = sourceUrl;
        this.externalEventId = externalEventId;
        this.firstSeenAt = firstSeenAt;
        this.lastSeenAt = lastSeenAt;
        this.extractedAt = extractedAt;
        this.sourceConfidence = sourceConfidence;
        this.officialSource = officialSource;
    }

    public UUID getId() { return id; }
    public UUID getOpportunityId() { return opportunityId; }
    public SourceEntity getSource() { return source; }
    public String getSourceUrl() { return sourceUrl; }
    public String getExternalEventId() { return externalEventId; }
    public Instant getFirstSeenAt() { return firstSeenAt; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public Instant getExtractedAt() { return extractedAt; }
    public double getSourceConfidence() { return sourceConfidence; }
    public boolean isOfficialSource() { return officialSource; }
}
