package com.hackorbit.projectlab;

import com.hackorbit.ai.AiPayloads.MentorChatResponseDto;
import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.projectlab.ProjectLabService.CreateSessionRequest;
import com.hackorbit.projectlab.ProjectLabService.LabTaskDto;
import com.hackorbit.projectlab.ProjectLabService.MentorChatRequest;
import com.hackorbit.projectlab.ProjectLabService.ProjectLabOverviewDto;
import com.hackorbit.projectlab.ProjectLabService.SessionDetailDto;
import com.hackorbit.projectlab.ProjectLabService.SessionSummaryDto;
import com.hackorbit.projectlab.ProjectLabService.UpdateLabTaskRequest;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/project-lab")
public class ProjectLabController {

    private final ProjectLabService projectLabService;

    public ProjectLabController(ProjectLabService projectLabService) {
        this.projectLabService = projectLabService;
    }

    @GetMapping("/projects")
    public ResponseEntity<ApiResponse<ProjectLabOverviewDto>> listProjects(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectLabService.listProjects(principal.userId())));
    }

    @PostMapping("/sessions")
    public ResponseEntity<ApiResponse<SessionSummaryDto>> createSession(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody CreateSessionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Project Lab session created",
                        projectLabService.createSession(principal.userId(), request)));
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<ApiResponse<SessionDetailDto>> getSession(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectLabService.getSession(principal.userId(), id)));
    }

    @GetMapping("/sessions/{id}/tasks")
    public ResponseEntity<ApiResponse<List<LabTaskDto>>> getTasks(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectLabService.getSessionTasks(principal.userId(), id)));
    }

    @PatchMapping("/sessions/{id}/tasks/{taskId}")
    public ResponseEntity<ApiResponse<LabTaskDto>> updateTask(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @PathVariable UUID taskId,
            @Valid @RequestBody UpdateLabTaskRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Task updated",
                projectLabService.updateTask(principal.userId(), id, taskId, request)));
    }

    @PostMapping("/sessions/{id}/chat")
    public ResponseEntity<ApiResponse<MentorChatResponseDto>> chat(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody MentorChatRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectLabService.chat(principal.userId(), id, request)));
    }
}
