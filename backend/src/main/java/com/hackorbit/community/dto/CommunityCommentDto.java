package com.hackorbit.community.dto;

import java.time.Instant;
import java.util.UUID;

public record CommunityCommentDto(
        UUID id,
        UUID postId,
        UUID authorId,
        String authorName,
        String authorAvatarUrl,
        String content,
        Instant createdAt,
        Instant updatedAt
) {}
