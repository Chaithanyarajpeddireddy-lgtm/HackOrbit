package com.hackorbit.certificates;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.certificates.dto.CertificateDownloadDto;
import com.hackorbit.certificates.dto.CertificateDto;
import com.hackorbit.certificates.dto.CertificateVerificationDto;
import com.hackorbit.certificates.dto.CreateCertificateRequest;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.users.UserRole;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/users/me/certificates")
    public ResponseEntity<ApiResponse<List<CertificateDto>>> myCertificates(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(certificateService.listMyCertificates(principal.userId())));
    }

    @PostMapping("/certificates")
    public ResponseEntity<ApiResponse<CertificateDto>> create(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody CreateCertificateRequest request
    ) {
        boolean isAdmin = principal.role() == UserRole.ADMIN;
        CertificateDto created = certificateService.create(principal.userId(), isAdmin, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Certificate stored", created));
    }

    @GetMapping("/certificates/{id}/download")
    public ResponseEntity<?> download(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean download
    ) {
        boolean isAdmin = principal.role() == UserRole.ADMIN;
        CertificateDownloadDto payload = certificateService.getDownload(principal.userId(), isAdmin, id);
        if (download) {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + payload.filename() + "\"")
                    .body(payload.printableHtml());
        }
        return ResponseEntity.ok(ApiResponse.ok(payload));
    }

    @GetMapping("/certificates/verify/{code}")
    public ResponseEntity<ApiResponse<CertificateVerificationDto>> verify(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(certificateService.verifyByCode(code)));
    }
}
