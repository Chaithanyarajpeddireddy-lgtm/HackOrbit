package com.hackorbit.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record CreatePostRequest(
        UUID opportunityId,

        @NotBlank(message = "title is required")
        @Size(min = 3, max = 255)
        String title,

        @NotBlank(message = "content is required")
        @Size(min = 3, max = 10000)
        String content,

        List<String> tags
) {}
