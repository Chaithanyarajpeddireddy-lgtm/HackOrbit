package com.hackorbit.community.dto;

import com.hackorbit.community.ReactionType;
import jakarta.validation.constraints.NotNull;

public record ReactRequest(
        @NotNull(message = "reactionType is required")
        ReactionType reactionType
) {}
