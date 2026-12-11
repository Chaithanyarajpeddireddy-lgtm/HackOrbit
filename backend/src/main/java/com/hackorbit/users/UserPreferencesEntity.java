package com.hackorbit.users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "user_preferences")
public class UserPreferencesEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "preferred_modes_json", columnDefinition = "TEXT")
    private String preferredModesJson;

    @Column(name = "preferred_categories_json", columnDefinition = "TEXT")
    private String preferredCategoriesJson;

    @Column(name = "preferred_countries_json", columnDefinition = "TEXT")
    private String preferredCountriesJson;

    @Column(name = "preferred_opportunity_types_json", columnDefinition = "TEXT")
    private String preferredOpportunityTypesJson;

    @Column(name = "min_prize", precision = 14, scale = 2)
    private BigDecimal minPrize;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserPreferencesEntity() {}

    public UserPreferencesEntity(UUID id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getPreferredModesJson() {
        return preferredModesJson;
    }

    public void setPreferredModesJson(String preferredModesJson) {
        this.preferredModesJson = preferredModesJson;
    }

    public String getPreferredCategoriesJson() {
        return preferredCategoriesJson;
    }

    public void setPreferredCategoriesJson(String preferredCategoriesJson) {
        this.preferredCategoriesJson = preferredCategoriesJson;
    }

    public String getPreferredCountriesJson() {
        return preferredCountriesJson;
    }

    public void setPreferredCountriesJson(String preferredCountriesJson) {
        this.preferredCountriesJson = preferredCountriesJson;
    }

    public String getPreferredOpportunityTypesJson() {
        return preferredOpportunityTypesJson;
    }

    public void setPreferredOpportunityTypesJson(String preferredOpportunityTypesJson) {
        this.preferredOpportunityTypesJson = preferredOpportunityTypesJson;
    }

    public BigDecimal getMinPrize() {
        return minPrize;
    }

    public void setMinPrize(BigDecimal minPrize) {
        this.minPrize = minPrize;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
