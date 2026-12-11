package com.hackorbit.competitions;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunityFilterRequest;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.service.OpportunityQueryService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/competitions")
public class CompetitionController {

    private final OpportunityQueryService queryService;

    public CompetitionController(OpportunityQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDto<OpportunitySummaryDto>>> list(
            @ModelAttribute OpportunityFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                queryService.search(filter.withEventType(OpportunityType.COMPETITION), page, size, sort)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OpportunityDetailDto>> detail(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getDetail(id, OpportunityType.COMPETITION)));
    }
}
