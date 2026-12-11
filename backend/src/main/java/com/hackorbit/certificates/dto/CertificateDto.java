package com.hackorbit.certificates.dto;

import com.hackorbit.opportunities.model.VerificationStatus;
import java.time.Instant;
import java.util.UUID;

public record CertificateDto(
        UUID id,
        UUID userId,
        UUID opportunityId,
        String opportunityTitle,
        String title,
        String issuer,
        String certificateCode,
        String fileUrl,
        Instant issuedAt,
        VerificationStatus verificationStatus,
        Instant createdAt
) {}
