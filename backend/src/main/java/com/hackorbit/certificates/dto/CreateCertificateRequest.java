package com.hackorbit.certificates.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record CreateCertificateRequest(
        UUID userId,
        UUID opportunityId,

        @NotBlank(message = "title is required")
        @Size(max = 255)
        String title,

        @NotBlank(message = "issuer is required")
        @Size(max = 200)
        String issuer,

        @Size(max = 80)
        String certificateCode,

        @Size(max = 512)
        String fileUrl,

        Instant issuedAt
) {}
