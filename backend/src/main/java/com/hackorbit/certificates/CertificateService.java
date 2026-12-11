package com.hackorbit.certificates;

import com.hackorbit.certificates.dto.CertificateDownloadDto;
import com.hackorbit.certificates.dto.CertificateDto;
import com.hackorbit.certificates.dto.CertificateVerificationDto;
import com.hackorbit.certificates.dto.CreateCertificateRequest;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.VerificationStatus;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.users.UserEntity;
import com.hackorbit.users.UserRepository;
import java.time.Instant;
import java.time.Year;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final OpportunityRepository opportunityRepository;

    public CertificateService(
            CertificateRepository certificateRepository,
            UserRepository userRepository,
            OpportunityRepository opportunityRepository
    ) {
        this.certificateRepository = certificateRepository;
        this.userRepository = userRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @Transactional(readOnly = true)
    public List<CertificateDto> listMyCertificates(UUID userId) {
        return certificateRepository.findByUserIdOrderByIssuedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public CertificateDto create(UUID actorUserId, boolean isAdmin, CreateCertificateRequest request) {
        UUID targetUserId = (isAdmin && request.userId() != null) ? request.userId() : actorUserId;
        if (!userRepository.existsById(targetUserId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Target user not found");
        }
        if (request.opportunityId() != null && !opportunityRepository.existsById(request.opportunityId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found");
        }

        String code = (request.certificateCode() == null || request.certificateCode().isBlank())
                ? generateCode()
                : request.certificateCode().trim().toUpperCase(Locale.ROOT);

        if (certificateRepository.existsByCertificateCodeIgnoreCase(code)) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "Certificate code already exists");
        }

        Instant issuedAt = request.issuedAt() != null
                ? request.issuedAt().truncatedTo(ChronoUnit.SECONDS)
                : Instant.now().truncatedTo(ChronoUnit.SECONDS);

        VerificationStatus status = isAdmin ? VerificationStatus.VERIFIED_OFFICIAL : VerificationStatus.VERIFIED_SECONDARY;
        CertificateEntity saved = certificateRepository.save(new CertificateEntity(
                UUID.randomUUID(),
                targetUserId,
                request.opportunityId(),
                request.title().trim(),
                request.issuer().trim(),
                code,
                request.fileUrl() == null || request.fileUrl().isBlank() ? null : request.fileUrl().trim(),
                issuedAt,
                status
        ));
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public CertificateDownloadDto getDownload(UUID actorUserId, boolean isAdmin, UUID certificateId) {
        CertificateEntity cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Certificate not found"));
        if (!isAdmin && !cert.getUserId().equals(actorUserId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to download this certificate");
        }
        String recipientName = userRepository.findById(cert.getUserId())
                .map(UserEntity::getName)
                .orElse("HackOrbit Participant");
        String opportunityTitle = resolveOpportunityTitle(cert.getOpportunityId());

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"><title>%s</title></head>
                <body style="font-family:Segoe UI,sans-serif;background:#090e1d;color:#f8fafc;padding:48px;">
                  <div style="max-width:760px;margin:auto;border:2px solid #38bdf8;border-radius:16px;padding:40px;background:#0f172a;">
                    <p style="color:#f97316;font-weight:700;letter-spacing:2px;">HACKORBIT VERIFIED CERTIFICATE</p>
                    <h1 style="margin:8px 0 16px;">%s</h1>
                    <p style="font-size:18px;">Awarded to <strong>%s</strong></p>
                    <p>Issued by: <strong>%s</strong>%s</p>
                    <p>Issued at (UTC): <strong>%s</strong></p>
                    <p>Verification Code: <code>%s</code> (%s)</p>
                  </div>
                </body>
                </html>
                """.formatted(
                HtmlUtils.htmlEscape(cert.getTitle()),
                HtmlUtils.htmlEscape(cert.getTitle()),
                HtmlUtils.htmlEscape(recipientName),
                HtmlUtils.htmlEscape(cert.getIssuer()),
                opportunityTitle != null ? " — " + HtmlUtils.htmlEscape(opportunityTitle) : "",
                cert.getIssuedAt().toString(),
                HtmlUtils.htmlEscape(cert.getCertificateCode()),
                cert.getVerificationStatus().name()
        );

        String filename = "hackorbit-certificate-" + cert.getCertificateCode() + ".html";
        return new CertificateDownloadDto(cert.getId(), filename, cert.getCertificateCode(), cert.getFileUrl(), html, cert.getIssuedAt());
    }

    @Transactional(readOnly = true)
    public CertificateVerificationDto verifyByCode(String code) {
        CertificateEntity cert = certificateRepository.findByCertificateCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Certificate code not found"));
        String recipientName = userRepository.findById(cert.getUserId())
                .map(UserEntity::getName)
                .orElse("Unknown");
        return new CertificateVerificationDto(
                true,
                cert.getId(),
                cert.getCertificateCode(),
                cert.getTitle(),
                cert.getIssuer(),
                recipientName,
                resolveOpportunityTitle(cert.getOpportunityId()),
                cert.getIssuedAt(),
                cert.getVerificationStatus()
        );
    }

    private CertificateDto toDto(CertificateEntity cert) {
        return new CertificateDto(
                cert.getId(),
                cert.getUserId(),
                cert.getOpportunityId(),
                resolveOpportunityTitle(cert.getOpportunityId()),
                cert.getTitle(),
                cert.getIssuer(),
                cert.getCertificateCode(),
                cert.getFileUrl(),
                cert.getIssuedAt(),
                cert.getVerificationStatus(),
                cert.getCreatedAt()
        );
    }

    private String resolveOpportunityTitle(UUID opportunityId) {
        if (opportunityId == null) {
            return null;
        }
        return opportunityRepository.findById(opportunityId)
                .map(OpportunityEntity::getTitle)
                .orElse(null);
    }

    private String generateCode() {
        int year = Year.now(ZoneOffset.UTC).getValue();
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return "HO-" + year + "-" + suffix;
    }
}
