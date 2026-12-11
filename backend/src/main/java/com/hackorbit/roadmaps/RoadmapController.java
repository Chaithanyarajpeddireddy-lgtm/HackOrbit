package com.hackorbit.roadmaps;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.roadmaps.RoadmapService.GenerateRoadmapRequest;
import com.hackorbit.roadmaps.RoadmapService.QueuedRoadmapDto;
import com.hackorbit.roadmaps.RoadmapService.RoadmapDetailDto;
import com.hackorbit.roadmaps.RoadmapService.RoadmapSummaryDto;
import com.hackorbit.roadmaps.RoadmapService.UpdateRoadmapRequest;
import com.hackorbit.users.UserRole;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @PostMapping("/problems/{id}/roadmaps")
    public ResponseEntity<ApiResponse<QueuedRoadmapDto>> generate(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) GenerateRoadmapRequest request
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Roadmap generation queued",
                        roadmapService.queueGenerate(principal.userId(), id, request)));
    }

    @GetMapping("/roadmaps/{id}")
    public ResponseEntity<ApiResponse<RoadmapDetailDto>> get(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        boolean isAdmin = principal.role() == UserRole.ADMIN;
        return ResponseEntity.ok(ApiResponse.ok(roadmapService.getRoadmap(principal.userId(), isAdmin, id)));
    }

    @PatchMapping("/roadmaps/{id}")
    public ResponseEntity<ApiResponse<RoadmapSummaryDto>> update(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestBody UpdateRoadmapRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Roadmap updated",
                roadmapService.updateRoadmap(principal.userId(), id, request)));
    }

    @PostMapping("/roadmaps/{id}/regenerate")
    public ResponseEntity<ApiResponse<QueuedRoadmapDto>> regenerate(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) GenerateRoadmapRequest request
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Roadmap regeneration queued",
                        roadmapService.queueRegenerate(principal.userId(), id, request)));
    }

    @GetMapping("/users/me/roadmaps")
    public ResponseEntity<ApiResponse<List<RoadmapSummaryDto>>> myRoadmaps(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(roadmapService.listMyRoadmaps(principal.userId())));
    }
}
