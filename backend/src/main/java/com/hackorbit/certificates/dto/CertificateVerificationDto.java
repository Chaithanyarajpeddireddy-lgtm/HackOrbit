package com.hackorbit.certificates.dto;

import com.hackorbit.opportunities.model.VerificationStatus;
import java.time.Instant;
import java.util.UUID;

public record CertificateVerificationDto(
        boolean valid,
        UUID certificateId,
        String certificateCode,
        String title,
        String issuer,
        String recipientName,
        String opportunityTitle,
        Instant issuedAt,
        VerificationStatus verificationStatus
) {}
