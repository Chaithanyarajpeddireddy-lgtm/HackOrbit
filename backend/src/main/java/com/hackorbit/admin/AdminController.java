package com.hackorbit.admin;

import com.hackorbit.admin.dto.AdminDashboardDto;
import com.hackorbit.admin.dto.AdminOpportunityRequest;
import com.hackorbit.admin.dto.AdminResearchJobDto;
import com.hackorbit.admin.dto.DiscoveryJobDto;
import com.hackorbit.admin.dto.DiscoveryStatsDto;
import com.hackorbit.admin.dto.DuplicateReviewItemDto;
import com.hackorbit.admin.dto.PatchAdminOpportunityRequest;
import com.hackorbit.admin.dto.RunDiscoveryRequest;
import com.hackorbit.admin.dto.UpdateAdminUserRequest;
import com.hackorbit.admin.dto.UpdateRegistrationStatusRequest;
import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.registrations.dto.RegistrationDto;
import com.hackorbit.users.UserRole;
import com.hackorbit.users.UserSummaryDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboard()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponseDto<UserSummaryDto>>> listUsers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listUsers(q, role, enabled, page, size)));
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserSummaryDto>> updateUser(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) UpdateAdminUserRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("User updated",
                adminService.updateUser(principal.userId(), id, request)));
    }

    @GetMapping("/opportunities")
    public ResponseEntity<ApiResponse<PageResponseDto<OpportunitySummaryDto>>> listOpportunities(
            @RequestParam(required = false) OpportunityType type,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listOpportunities(type, q, page, size)));
    }

    @PostMapping("/opportunities")
    public ResponseEntity<ApiResponse<OpportunityDetailDto>> createOpportunity(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody AdminOpportunityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Opportunity created",
                        adminService.createOpportunity(principal.userId(), request)));
    }

    @PatchMapping("/opportunities/{id}")
    public ResponseEntity<ApiResponse<OpportunityDetailDto>> updateOpportunity(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) PatchAdminOpportunityRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Opportunity updated",
                adminService.updateOpportunity(principal.userId(), id, request)));
    }

    @DeleteMapping("/opportunities/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOpportunity(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        adminService.deleteOpportunity(principal.userId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Opportunity deleted", null));
    }

    @PatchMapping("/registrations/{id}/status")
    public ResponseEntity<ApiResponse<RegistrationDto>> reviewRegistration(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateRegistrationStatusRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Registration status updated",
                adminService.reviewRegistration(principal.userId(), id, request.status())));
    }

    @PostMapping("/discovery/run")
    public ResponseEntity<ApiResponse<DiscoveryJobDto>> runDiscovery(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @RequestBody(required = false) RunDiscoveryRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Discovery job executed",
                adminService.runDiscoveryJob(principal.userId(), request)));
    }

    @GetMapping("/discovery/jobs")
    public ResponseEntity<ApiResponse<List<DiscoveryJobDto>>> listDiscoveryJobs() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listDiscoveryJobs()));
    }

    @GetMapping("/discovery/jobs/{id}")
    public ResponseEntity<ApiResponse<DiscoveryJobDto>> getDiscoveryJob(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDiscoveryJob(id)));
    }

    @PostMapping("/discovery/jobs/{id}/retry")
    public ResponseEntity<ApiResponse<DiscoveryJobDto>> retryDiscoveryJob(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Discovery job retried",
                adminService.retryDiscoveryJob(principal.userId(), id)));
    }

    @GetMapping("/discovery/stats")
    public ResponseEntity<ApiResponse<DiscoveryStatsDto>> discoveryStats() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDiscoveryStats()));
    }

    @GetMapping("/review-queue")
    public ResponseEntity<ApiResponse<List<DuplicateReviewItemDto>>> reviewQueue(
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listReviewQueue(status)));
    }

    @PostMapping("/review-queue/{id}/approve")
    public ResponseEntity<ApiResponse<DuplicateReviewItemDto>> approveReviewItem(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Review item approved",
                adminService.approveReviewItem(principal.userId(), id)));
    }

    @PostMapping("/review-queue/{id}/reject")
    public ResponseEntity<ApiResponse<DuplicateReviewItemDto>> rejectReviewItem(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Review item rejected",
                adminService.rejectReviewItem(principal.userId(), id)));
    }

    @GetMapping("/research/jobs")
    public ResponseEntity<ApiResponse<List<AdminResearchJobDto>>> researchJobs() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listResearchJobs()));
    }
}
