package com.hackorbit.admin;

import com.hackorbit.admin.dto.AdminSourceDto;
import com.hackorbit.admin.dto.AdminSourceRequest;
import com.hackorbit.admin.dto.PatchAdminSourceRequest;
import com.hackorbit.admin.dto.SourceHealthDto;
import com.hackorbit.admin.dto.ToggleSourceEnabledRequest;
import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/sources")
public class AdminSourceController {

    private final AdminService adminService;

    public AdminSourceController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminSourceDto>> getSource(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSource(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AdminSourceDto>> createSource(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody AdminSourceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Source created", adminService.createSource(principal.userId(), request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminSourceDto>> updateSource(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) PatchAdminSourceRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Source updated",
                adminService.updateSource(principal.userId(), id, request)));
    }

    @PatchMapping("/{id}/enabled")
    public ResponseEntity<ApiResponse<AdminSourceDto>> toggleEnabled(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody ToggleSourceEnabledRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Source status updated",
                adminService.toggleSourceEnabled(principal.userId(), id, request.enabled())));
    }

    @GetMapping("/{id}/health")
    public ResponseEntity<ApiResponse<SourceHealthDto>> getHealth(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSourceHealth(id)));
    }
}
