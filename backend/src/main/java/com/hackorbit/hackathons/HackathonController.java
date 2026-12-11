package com.hackorbit.hackathons;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.opportunities.dto.ChangeHistoryDto;
import com.hackorbit.opportunities.dto.EventSourceDto;
import com.hackorbit.opportunities.dto.LinkedOrganizationDto;
import com.hackorbit.opportunities.dto.LinkedPersonDto;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunityFilterRequest;
import com.hackorbit.opportunities.dto.OpportunityMatchDto;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.dto.ProblemStatementDto;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.service.OpportunityMatchService;
import com.hackorbit.opportunities.service.OpportunityQueryService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hackathons")
public class HackathonController {

    private final OpportunityQueryService queryService;
    private final OpportunityMatchService matchService;

    public HackathonController(
            OpportunityQueryService queryService,
            OpportunityMatchService matchService
    ) {
        this.queryService = queryService;
        this.matchService = matchService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDto<OpportunitySummaryDto>>> list(
            @ModelAttribute OpportunityFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                queryService.search(filter.withEventType(OpportunityType.HACKATHON), page, size, sort)));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<PageResponseDto<OpportunitySummaryDto>>> upcoming(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getUpcomingHackathons(page, size)));
    }

    @GetMapping("/recently-updated")
    public ResponseEntity<ApiResponse<PageResponseDto<OpportunitySummaryDto>>> recentlyUpdated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getRecentlyUpdatedHackathons(page, size)));
    }

    @GetMapping("/matches")
    public ResponseEntity<ApiResponse<List<OpportunityMatchDto>>> matches(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(matchService.matchHackathonsForUser(principal.userId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OpportunityDetailDto>> detail(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getDetail(id, OpportunityType.HACKATHON)));
    }

    @GetMapping("/{id}/sources")
    public ResponseEntity<ApiResponse<List<EventSourceDto>>> sources(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getSources(id)));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<ChangeHistoryDto>>> history(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getChangeHistory(id)));
    }

    @GetMapping("/{id}/organizations")
    public ResponseEntity<ApiResponse<List<LinkedOrganizationDto>>> organizations(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getOrganizations(id)));
    }

    @GetMapping("/{id}/people")
    public ResponseEntity<ApiResponse<List<LinkedPersonDto>>> people(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getPeople(id)));
    }

    @GetMapping("/{id}/problems")
    public ResponseEntity<ApiResponse<List<ProblemStatementDto>>> problems(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getProblems(id)));
    }
}
