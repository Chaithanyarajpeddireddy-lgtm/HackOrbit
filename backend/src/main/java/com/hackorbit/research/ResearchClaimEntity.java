package com.hackorbit.research;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "research_claims")
public class ResearchClaimEntity {

    @Id
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(name = "claim_text", nullable = false, columnDefinition = "TEXT")
    private String claimText;

    @Column(name = "claim_type", nullable = false, length = 64)
    private String claimType;

    @Column(name = "information_class", nullable = false, length = 32)
    private String informationClass;

    @Column(nullable = false)
    private double confidence;

    @Column(name = "verification_status", nullable = false, length = 32)
    private String verificationStatus;

    protected ResearchClaimEntity() {}

    public ResearchClaimEntity(
            UUID id,
            UUID reportId,
            String claimText,
            String claimType,
            String informationClass,
            double confidence,
            String verificationStatus
    ) {
        this.id = id;
        this.reportId = reportId;
        this.claimText = claimText;
        this.claimType = claimType;
        this.informationClass = informationClass;
        this.confidence = confidence;
        this.verificationStatus = verificationStatus;
    }

    public UUID getId() { return id; }
    public UUID getReportId() { return reportId; }
    public String getClaimText() { return claimText; }
    public String getClaimType() { return claimType; }
    public String getInformationClass() { return informationClass; }
    public double getConfidence() { return confidence; }
    public String getVerificationStatus() { return verificationStatus; }
}
