package com.hackorbit.research;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.research.ResearchAndProblemService.CombinedIntelligenceDto;
import com.hackorbit.research.ResearchAndProblemService.QueuedJobDto;
import com.hackorbit.research.ResearchAndProblemService.ResearchJobDto;
import com.hackorbit.research.ResearchAndProblemService.ResearchReportDto;
import com.hackorbit.users.UserRole;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ResearchController {

    private final ResearchAndProblemService service;

    public ResearchController(ResearchAndProblemService service) {
        this.service = service;
    }

    @PostMapping("/hackathons/{id}/research")
    public ResponseEntity<ApiResponse<QueuedJobDto>> triggerResearch(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Research queued", service.queueOpportunityResearch(principal.userId(), id)));
    }

    @GetMapping("/hackathons/{id}/research")
    public ResponseEntity<ApiResponse<List<ResearchReportDto>>> listReports(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(service.listReportsForOpportunity(id)));
    }

    @GetMapping("/research/{reportId}")
    public ResponseEntity<ApiResponse<ResearchReportDto>> getReport(@PathVariable UUID reportId) {
        return ResponseEntity.ok(ApiResponse.ok(service.getReport(reportId)));
    }

    @PostMapping("/research/{reportId}/retry")
    public ResponseEntity<ApiResponse<QueuedJobDto>> retryReport(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID reportId
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Research retry queued", service.retryReport(principal.userId(), reportId)));
    }

    @GetMapping("/hackathons/{id}/intelligence")
    public ResponseEntity<ApiResponse<CombinedIntelligenceDto>> getIntelligence(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(service.getCombinedIntelligence(id)));
    }

    @GetMapping("/research/jobs/{jobId}")
    public ResponseEntity<ApiResponse<ResearchJobDto>> getJob(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID jobId
    ) {
        boolean isAdmin = principal.role() == UserRole.ADMIN;
        return ResponseEntity.ok(ApiResponse.ok(service.getJob(principal.userId(), isAdmin, jobId)));
    }
}
