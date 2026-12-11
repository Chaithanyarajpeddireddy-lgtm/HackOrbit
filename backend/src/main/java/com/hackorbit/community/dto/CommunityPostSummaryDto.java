package com.hackorbit.community.dto;

import com.hackorbit.community.ReactionType;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CommunityPostSummaryDto(
        UUID id,
        UUID opportunityId,
        UUID authorId,
        String authorName,
        String authorAvatarUrl,
        String title,
        String content,
        List<String> tags,
        long commentCount,
        long totalReactions,
        Map<ReactionType, Long> reactionCounts,
        Instant createdAt,
        Instant updatedAt
) {}
