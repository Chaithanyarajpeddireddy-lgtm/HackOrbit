package com.hackorbit.organizations;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    private final OrganizationRepository organizationRepository;

    public OrganizationController(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrganizationDto>> getOne(@PathVariable UUID id) {
        OrganizationEntity org = organizationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Organization not found"));
        return ResponseEntity.ok(ApiResponse.ok(new OrganizationDto(
                org.getId(),
                org.getName(),
                org.getWebsite(),
                org.getDescription(),
                org.getIndustry(),
                org.getProfileStatus(),
                org.getUpdatedAt()
        )));
    }

    public record OrganizationDto(
            UUID id,
            String name,
            String website,
            String description,
            String industry,
            String profileStatus,
            Instant updatedAt
    ) {}
}
