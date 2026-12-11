package com.hackorbit.notifications;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.notifications.dto.MarkAllReadDto;
import com.hackorbit.notifications.dto.NotificationDto;
import com.hackorbit.notifications.dto.NotificationPreferencesDto;
import com.hackorbit.notifications.dto.UnreadCountDto;
import com.hackorbit.notifications.dto.UpdateNotificationPreferencesRequest;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDto<NotificationDto>>> list(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.listForUser(principal.userId(), unreadOnly, page, size)));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<UnreadCountDto>> unreadCount(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getUnreadCount(principal.userId())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationDto>> markRead(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Notification marked read",
                notificationService.markRead(principal.userId(), id)));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<MarkAllReadDto>> markAllRead(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked read",
                notificationService.markAllRead(principal.userId())));
    }

    @GetMapping("/preferences")
    public ResponseEntity<ApiResponse<NotificationPreferencesDto>> getPreferences(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getPreferences(principal.userId())));
    }

    @PatchMapping("/preferences")
    public ResponseEntity<ApiResponse<NotificationPreferencesDto>> updatePreferences(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @RequestBody(required = false) UpdateNotificationPreferencesRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Notification preferences updated",
                notificationService.updatePreferences(principal.userId(), request)));
    }
}
