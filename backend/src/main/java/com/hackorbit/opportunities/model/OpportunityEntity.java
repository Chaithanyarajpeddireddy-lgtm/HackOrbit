package com.hackorbit.opportunities.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "opportunities")
public class OpportunityEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "opportunity_type", nullable = false, length = 32)
    private OpportunityType opportunityType;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "normalized_title", nullable = false, length = 255)
    private String normalizedTitle;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(name = "official_url", nullable = false, length = 512)
    private String officialUrl;

    @Column(name = "registration_url", length = 512)
    private String registrationUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_status", nullable = false, length = 32)
    private EventStatus eventStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", nullable = false, length = 32)
    private RegistrationStatus registrationStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "participation_mode", nullable = false, length = 32)
    private ParticipationMode participationMode;

    @Column(name = "country_code", length = 8)
    private String countryCode;

    @Column(name = "country_name", length = 120)
    private String countryName;

    @Column(length = 120)
    private String city;

    @Column(length = 255)
    private String venue;

    private Double latitude;

    private Double longitude;

    @Column(name = "coordinates_verified", nullable = false)
    private boolean coordinatesVerified;

    @Column(name = "registration_start")
    private Instant registrationStart;

    @Column(name = "registration_deadline")
    private Instant registrationDeadline;

    @Column(name = "event_start")
    private Instant eventStart;

    @Column(name = "event_end")
    private Instant eventEnd;

    @Column(name = "prize_amount", precision = 14, scale = 2)
    private BigDecimal prizeAmount;

    @Column(name = "prize_currency", length = 16)
    private String prizeCurrency;

    @Column(name = "eligibility_json", columnDefinition = "TEXT")
    private String eligibilityJson;

    @Column(name = "team_size_min")
    private Integer teamSizeMin;

    @Column(name = "team_size_max")
    private Integer teamSizeMax;

    @Column(name = "judging_criteria_json", columnDefinition = "TEXT")
    private String judgingCriteriaJson;

    @Column(name = "required_skills_json", columnDefinition = "TEXT")
    private String requiredSkillsJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 32)
    private VerificationStatus verificationStatus;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OpportunityEntity() {}

    public OpportunityEntity(
            UUID id,
            OpportunityType opportunityType,
            String title,
            String normalizedTitle,
            String description,
            String category,
            String officialUrl,
            EventStatus eventStatus,
            RegistrationStatus registrationStatus,
            ParticipationMode participationMode,
            VerificationStatus verificationStatus
    ) {
        this.id = id;
        this.opportunityType = opportunityType;
        this.title = title;
        this.normalizedTitle = normalizedTitle;
        this.description = description;
        this.category = category;
        this.officialUrl = officialUrl;
        this.eventStatus = eventStatus;
        this.registrationStatus = registrationStatus;
        this.participationMode = participationMode;
        this.verificationStatus = verificationStatus;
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
    public OpportunityType getOpportunityType() { return opportunityType; }
    public void setOpportunityType(OpportunityType opportunityType) { this.opportunityType = opportunityType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getNormalizedTitle() { return normalizedTitle; }
    public void setNormalizedTitle(String normalizedTitle) { this.normalizedTitle = normalizedTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getOfficialUrl() { return officialUrl; }
    public void setOfficialUrl(String officialUrl) { this.officialUrl = officialUrl; }
    public String getRegistrationUrl() { return registrationUrl; }
    public void setRegistrationUrl(String registrationUrl) { this.registrationUrl = registrationUrl; }
    public EventStatus getEventStatus() { return eventStatus; }
    public void setEventStatus(EventStatus eventStatus) { this.eventStatus = eventStatus; }
    public RegistrationStatus getRegistrationStatus() { return registrationStatus; }
    public void setRegistrationStatus(RegistrationStatus registrationStatus) { this.registrationStatus = registrationStatus; }
    public ParticipationMode getParticipationMode() { return participationMode; }
    public void setParticipationMode(ParticipationMode participationMode) { this.participationMode = participationMode; }
    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public String getCountryName() { return countryName; }
    public void setCountryName(String countryName) { this.countryName = countryName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public boolean isCoordinatesVerified() { return coordinatesVerified; }
    public void setCoordinatesVerified(boolean coordinatesVerified) { this.coordinatesVerified = coordinatesVerified; }
    public Instant getRegistrationStart() { return registrationStart; }
    public void setRegistrationStart(Instant registrationStart) { this.registrationStart = registrationStart; }
    public Instant getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(Instant registrationDeadline) { this.registrationDeadline = registrationDeadline; }
    public Instant getEventStart() { return eventStart; }
    public void setEventStart(Instant eventStart) { this.eventStart = eventStart; }
    public Instant getEventEnd() { return eventEnd; }
    public void setEventEnd(Instant eventEnd) { this.eventEnd = eventEnd; }
    public BigDecimal getPrizeAmount() { return prizeAmount; }
    public void setPrizeAmount(BigDecimal prizeAmount) { this.prizeAmount = prizeAmount; }
    public String getPrizeCurrency() { return prizeCurrency; }
    public void setPrizeCurrency(String prizeCurrency) { this.prizeCurrency = prizeCurrency; }
    public String getEligibilityJson() { return eligibilityJson; }
    public void setEligibilityJson(String eligibilityJson) { this.eligibilityJson = eligibilityJson; }
    public Integer getTeamSizeMin() { return teamSizeMin; }
    public void setTeamSizeMin(Integer teamSizeMin) { this.teamSizeMin = teamSizeMin; }
    public Integer getTeamSizeMax() { return teamSizeMax; }
    public void setTeamSizeMax(Integer teamSizeMax) { this.teamSizeMax = teamSizeMax; }
    public String getJudgingCriteriaJson() { return judgingCriteriaJson; }
    public void setJudgingCriteriaJson(String judgingCriteriaJson) { this.judgingCriteriaJson = judgingCriteriaJson; }
    public String getRequiredSkillsJson() { return requiredSkillsJson; }
    public void setRequiredSkillsJson(String requiredSkillsJson) { this.requiredSkillsJson = requiredSkillsJson; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public Instant getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(Instant lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
