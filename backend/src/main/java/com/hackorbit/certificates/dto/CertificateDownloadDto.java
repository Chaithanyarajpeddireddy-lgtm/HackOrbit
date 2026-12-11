package com.hackorbit.certificates.dto;

import java.time.Instant;
import java.util.UUID;

public record CertificateDownloadDto(
        UUID id,
        String filename,
        String certificateCode,
        String fileUrl,
        String printableHtml,
        Instant issuedAt
) {}
