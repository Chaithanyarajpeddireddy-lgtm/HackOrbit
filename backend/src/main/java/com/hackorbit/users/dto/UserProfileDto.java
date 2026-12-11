package com.hackorbit.users.dto;

import com.hackorbit.skills.UserSkillDto;
import com.hackorbit.users.UserRole;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UserProfileDto(
        UUID id,
        String name,
        String email,
        UserRole role,
        boolean enabled,
        String bio,
        String avatarUrl,
        String location,
        List<String> interests,
        Map<String, Object> personalInfo,
        List<UserSkillDto> skills,
        Instant createdAt,
        Instant updatedAt
) {}
