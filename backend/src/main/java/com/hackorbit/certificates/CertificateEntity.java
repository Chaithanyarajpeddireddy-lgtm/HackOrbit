package com.hackorbit.certificates;

import com.hackorbit.opportunities.model.VerificationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "certificates")
public class CertificateEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "opportunity_id")
    private UUID opportunityId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 200)
    private String issuer;

    @Column(name = "certificate_code", nullable = false, unique = true, length = 80)
    private String certificateCode;

    @Column(name = "file_url", length = 512)
    private String fileUrl;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 32)
    private VerificationStatus verificationStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CertificateEntity() {}

    public CertificateEntity(
            UUID id,
            UUID userId,
            UUID opportunityId,
            String title,
            String issuer,
            String certificateCode,
            String fileUrl,
            Instant issuedAt,
            VerificationStatus verificationStatus
    ) {
        this.id = id;
        this.userId = userId;
        this.opportunityId = opportunityId;
        this.title = title;
        this.issuer = issuer;
        this.certificateCode = certificateCode;
        this.fileUrl = fileUrl;
        this.issuedAt = issuedAt;
        this.verificationStatus = verificationStatus;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        if (this.issuedAt == null) {
            this.issuedAt = now;
        }
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getOpportunityId() { return opportunityId; }
    public String getTitle() { return title; }
    public String getIssuer() { return issuer; }
    public String getCertificateCode() { return certificateCode; }
    public String getFileUrl() { return fileUrl; }
    public Instant getIssuedAt() { return issuedAt; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public Instant getCreatedAt() { return createdAt; }
}
