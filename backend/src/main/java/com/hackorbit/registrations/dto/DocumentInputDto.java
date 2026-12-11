package com.hackorbit.registrations.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentInputDto(
        @NotBlank(message = "documentType is required")
        @Size(max = 80)
        String documentType,

        @NotBlank(message = "fileName is required")
        @Size(max = 255)
        String fileName,

        @Size(max = 512)
        String fileUrl,

        @Size(max = 255)
        String storageKey,

        @Size(max = 120)
        String mimeType
) {}
