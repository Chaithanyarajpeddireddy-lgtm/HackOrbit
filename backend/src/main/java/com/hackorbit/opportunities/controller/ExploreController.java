package com.hackorbit.opportunities.controller;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.opportunities.dto.ExploreFiltersDto;
import com.hackorbit.opportunities.dto.GlobeResponseDto;
import com.hackorbit.opportunities.dto.OpportunityFilterRequest;
import com.hackorbit.opportunities.service.OpportunityQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/explore")
public class ExploreController {

    private final OpportunityQueryService queryService;

    public ExploreController(OpportunityQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/globe")
    public ResponseEntity<ApiResponse<GlobeResponseDto>> globe(@ModelAttribute OpportunityFilterRequest filter) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getGlobeData(filter)));
    }

    @GetMapping("/filters")
    public ResponseEntity<ApiResponse<ExploreFiltersDto>> filters() {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getExploreFilters()));
    }
}
