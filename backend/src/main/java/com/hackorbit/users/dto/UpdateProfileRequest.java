package com.hackorbit.users.dto;

import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

public record UpdateProfileRequest(
        @Size(min = 2, max = 120) String name,
        @Size(max = 2000) String bio,
        @Size(max = 512) String avatarUrl,
        @Size(max = 160) String location,
        List<String> interests,
        Map<String, Object> personalInfo
) {}
