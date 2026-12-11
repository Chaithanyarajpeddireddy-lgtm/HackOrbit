package com.hackorbit.people;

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
@Table(name = "people")
public class PersonEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "professional_title", length = 200)
    private String professionalTitle;

    @Column(columnDefinition = "TEXT")
    private String biography;

    @Column(name = "organization_name", length = 200)
    private String organizationName;

    @Column(name = "public_profile_url", length = 512)
    private String publicProfileUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PersonEntity() {}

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
    public String getProfessionalTitle() { return professionalTitle; }
    public String getBiography() { return biography; }
    public String getOrganizationName() { return organizationName; }
    public String getPublicProfileUrl() { return publicProfileUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
