package com.hackorbit.opportunities.controller;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.opportunities.dto.CalendarExportDto;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunityFilterRequest;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.service.CalendarExportService;
import com.hackorbit.opportunities.service.OpportunityQueryService;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/opportunities")
public class OpportunityController {

    private final OpportunityQueryService queryService;
    private final CalendarExportService calendarExportService;

    public OpportunityController(
            OpportunityQueryService queryService,
            CalendarExportService calendarExportService
    ) {
        this.queryService = queryService;
        this.calendarExportService = calendarExportService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDto<OpportunitySummaryDto>>> list(
            @ModelAttribute OpportunityFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.search(filter, page, size, sort)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OpportunityDetailDto>> detail(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getDetail(id, null)));
    }

    @GetMapping("/{id}/calendar")
    public ResponseEntity<?> exportCalendar(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean download
    ) {
        CalendarExportDto export = calendarExportService.buildExport(id);
        if (download) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/calendar; charset=utf-8"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + export.filename() + "\"")
                    .body(export.icsContent());
        }
        return ResponseEntity.ok(ApiResponse.ok(export));
    }
}
