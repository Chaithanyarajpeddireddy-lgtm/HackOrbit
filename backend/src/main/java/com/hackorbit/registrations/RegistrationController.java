package com.hackorbit.registrations;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.registrations.dto.DocumentInputDto;
import com.hackorbit.registrations.dto.RegisterOpportunityRequest;
import com.hackorbit.registrations.dto.RegistrationDocumentDto;
import com.hackorbit.registrations.dto.RegistrationDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/opportunities/{id}/register")
    public ResponseEntity<ApiResponse<RegistrationDto>> registerOpportunity(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) RegisterOpportunityRequest request
    ) {
        RegistrationDto dto = registrationService.register(principal.userId(), id, null, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted", dto));
    }

    @PostMapping("/competitions/{id}/register")
    public ResponseEntity<ApiResponse<RegistrationDto>> registerCompetition(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) RegisterOpportunityRequest request
    ) {
        RegistrationDto dto = registrationService.register(principal.userId(), id, OpportunityType.COMPETITION, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Competition registration submitted", dto));
    }

    @PostMapping(value = "/registrations/{id}/documents", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<RegistrationDocumentDto>> addDocumentJson(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody DocumentInputDto request
    ) {
        RegistrationDocumentDto dto = registrationService.addDocument(principal.userId(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document attached", dto));
    }

    @PostMapping(value = "/registrations/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<RegistrationDocumentDto>> addDocumentMultipart(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "SUPPORTING_DOCUMENT") String documentType,
            @RequestPart("file") MultipartFile file
    ) {
        String fileName = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        String storageKey = "registrations/" + id + "/" + UUID.randomUUID() + "-" + fileName;
        DocumentInputDto input = new DocumentInputDto(
                documentType,
                fileName,
                null,
                storageKey,
                file.getContentType()
        );
        RegistrationDocumentDto dto = registrationService.addDocument(principal.userId(), id, input);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document uploaded", dto));
    }

    @PatchMapping("/registrations/{id}/withdraw")
    public ResponseEntity<ApiResponse<RegistrationDto>> withdraw(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Application withdrawn",
                registrationService.withdraw(principal.userId(), id)));
    }

    @GetMapping("/users/me/applications")
    public ResponseEntity<ApiResponse<List<RegistrationDto>>> myApplications(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(registrationService.getMyApplications(principal.userId())));
    }

    @GetMapping("/users/me/registered-hackathons")
    public ResponseEntity<ApiResponse<List<RegistrationDto>>> myRegisteredHackathons(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(registrationService.getMyRegisteredHackathons(principal.userId())));
    }
}
