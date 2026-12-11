package com.hackorbit.community;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.community.dto.CommunityCommentDto;
import com.hackorbit.community.dto.CommunityPostDetailDto;
import com.hackorbit.community.dto.CommunityPostSummaryDto;
import com.hackorbit.community.dto.CreateCommentRequest;
import com.hackorbit.community.dto.CreatePostRequest;
import com.hackorbit.community.dto.ReactRequest;
import com.hackorbit.users.UserRole;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/community/posts")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDto<CommunityPostSummaryDto>>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID opportunityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(communityService.listPosts(q, opportunityId, page, size)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CommunityPostSummaryDto>> create(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody CreatePostRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Post created", communityService.createPost(principal.userId(), request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CommunityPostDetailDto>> detail(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        UUID viewerId = principal != null ? principal.userId() : null;
        return ResponseEntity.ok(ApiResponse.ok(communityService.getPost(id, viewerId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        boolean isAdmin = principal.role() == UserRole.ADMIN;
        communityService.deletePost(principal.userId(), isAdmin, id);
        return ResponseEntity.ok(ApiResponse.ok("Post deleted", null));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<List<CommunityCommentDto>>> comments(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(communityService.listComments(id)));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<CommunityCommentDto>> addComment(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Comment added",
                        communityService.addComment(principal.userId(), id, request)));
    }

    @PostMapping("/{id}/reactions")
    public ResponseEntity<ApiResponse<Map<ReactionType, Long>>> react(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody ReactRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Reaction saved",
                communityService.react(principal.userId(), id, request.reactionType())));
    }

    @DeleteMapping("/{id}/reactions")
    public ResponseEntity<ApiResponse<Map<ReactionType, Long>>> unreact(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Reaction removed",
                communityService.removeReaction(principal.userId(), id)));
    }
}
