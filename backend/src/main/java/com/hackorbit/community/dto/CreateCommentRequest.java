package com.hackorbit.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank(message = "content is required")
        @Size(min = 1, max = 3000)
        String content
) {}
