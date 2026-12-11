package com.hackorbit.opportunities.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sources")
public class SourceEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "base_url", nullable = false, length = 512)
    private String baseUrl;

    @Column(name = "source_type", nullable = false, length = 48)
    private String sourceType;

    @Column(name = "access_method", nullable = false, length = 64)
    private String accessMethod;

    @Column(name = "terms_url", length = 512)
    private String termsUrl;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "rate_limit_policy", length = 255)
    private String rateLimitPolicy;

    @Column(name = "health_status", nullable = false, length = 32)
    private String healthStatus;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "last_success_at")
    private Instant lastSuccessAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SourceEntity() {}

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getBaseUrl() { return baseUrl; }
    public String getSourceType() { return sourceType; }
    public String getAccessMethod() { return accessMethod; }
    public String getTermsUrl() { return termsUrl; }
    public boolean isEnabled() { return enabled; }
    public String getRateLimitPolicy() { return rateLimitPolicy; }
    public String getHealthStatus() { return healthStatus; }
    public Instant getLastCheckedAt() { return lastCheckedAt; }
    public Instant getLastSuccessAt() { return lastSuccessAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
