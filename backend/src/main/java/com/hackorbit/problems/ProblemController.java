package com.hackorbit.problems;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.opportunities.dto.ProblemStatementDto;
import com.hackorbit.research.ResearchAndProblemService;
import com.hackorbit.research.ResearchAndProblemService.PaperDto;
import com.hackorbit.research.ResearchAndProblemService.ProblemAnalysisViewDto;
import com.hackorbit.research.ResearchAndProblemService.QueuedJobDto;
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
@RequestMapping("/api/v1/problems")
public class ProblemController {

    private final ProblemStatementRepository problemRepository;
    private final ResearchAndProblemService researchService;

    public ProblemController(
            ProblemStatementRepository problemRepository,
            ResearchAndProblemService researchService
    ) {
        this.problemRepository = problemRepository;
        this.researchService = researchService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProblemStatementDto>> getOne(@PathVariable UUID id) {
        ProblemStatementEntity p = problemRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Problem statement not found"));
        return ResponseEntity.ok(ApiResponse.ok(new ProblemStatementDto(
                p.getId(),
                p.getOpportunityId(),
                p.getTitle(),
                p.getOfficialDescription(),
                p.getNormalizedDescription(),
                p.getCategory(),
                p.getTrackName(),
                p.getSourceUrl(),
                p.getVerificationStatus(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        )));
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<ApiResponse<QueuedJobDto>> analyze(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Problem analysis queued",
                        researchService.queueProblemAnalysis(principal.userId(), id)));
    }

    @GetMapping("/{id}/analysis")
    public ResponseEntity<ApiResponse<ProblemAnalysisViewDto>> getAnalysis(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(researchService.getProblemAnalysis(id)));
    }

    @PostMapping("/{id}/papers/discover")
    public ResponseEntity<ApiResponse<QueuedJobDto>> discoverPapers(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Paper discovery queued",
                        researchService.queuePaperDiscovery(principal.userId(), id)));
    }

    @GetMapping("/{id}/papers")
    public ResponseEntity<ApiResponse<List<PaperDto>>> getPapers(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(researchService.getPapers(id)));
    }
}
