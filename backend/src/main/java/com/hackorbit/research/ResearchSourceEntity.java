package com.hackorbit.research;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "research_sources")
public class ResearchSourceEntity {

    @Id
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(nullable = false, length = 512)
    private String url;

    @Column(name = "canonical_url", length = 512)
    private String canonicalUrl;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 200)
    private String publisher;

    @Column(name = "source_type", nullable = false, length = 48)
    private String sourceType;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "accessed_at", nullable = false)
    private Instant accessedAt;

    @Column(name = "authority_level", nullable = false, length = 32)
    private String authorityLevel;

    protected ResearchSourceEntity() {}

    public ResearchSourceEntity(
            UUID id,
            UUID reportId,
            String url,
            String canonicalUrl,
            String title,
            String publisher,
            String sourceType,
            Instant accessedAt,
            String authorityLevel
    ) {
        this.id = id;
        this.reportId = reportId;
        this.url = url;
        this.canonicalUrl = canonicalUrl;
        this.title = title;
        this.publisher = publisher;
        this.sourceType = sourceType;
        this.accessedAt = accessedAt;
        this.authorityLevel = authorityLevel;
    }

    public UUID getId() { return id; }
    public UUID getReportId() { return reportId; }
    public String getUrl() { return url; }
    public String getCanonicalUrl() { return canonicalUrl; }
    public String getTitle() { return title; }
    public String getPublisher() { return publisher; }
    public String getSourceType() { return sourceType; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getAccessedAt() { return accessedAt; }
    public String getAuthorityLevel() { return authorityLevel; }
}
