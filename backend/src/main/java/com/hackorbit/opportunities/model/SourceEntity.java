package com.hackorbit.opportunities.model;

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

    public SourceEntity(
            UUID id,
            String name,
            String baseUrl,
            String sourceType,
            String accessMethod,
            String termsUrl,
            boolean enabled,
            String rateLimitPolicy,
            String healthStatus
    ) {
        this.id = id;
        this.name = name;
        this.baseUrl = baseUrl;
        this.sourceType = sourceType;
        this.accessMethod = accessMethod;
        this.termsUrl = termsUrl;
        this.enabled = enabled;
        this.rateLimitPolicy = rateLimitPolicy;
        this.healthStatus = healthStatus;
    }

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
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getAccessMethod() { return accessMethod; }
    public void setAccessMethod(String accessMethod) { this.accessMethod = accessMethod; }
    public String getTermsUrl() { return termsUrl; }
    public void setTermsUrl(String termsUrl) { this.termsUrl = termsUrl; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getRateLimitPolicy() { return rateLimitPolicy; }
    public void setRateLimitPolicy(String rateLimitPolicy) { this.rateLimitPolicy = rateLimitPolicy; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public Instant getLastCheckedAt() { return lastCheckedAt; }
    public void setLastCheckedAt(Instant lastCheckedAt) { this.lastCheckedAt = lastCheckedAt; }
    public Instant getLastSuccessAt() { return lastSuccessAt; }
    public void setLastSuccessAt(Instant lastSuccessAt) { this.lastSuccessAt = lastSuccessAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
