package com.hackorbit.users;

import java.time.Instant;
import java.util.UUID;

public record UserSummaryDto(
        UUID id,
        String name,
        String email,
        UserRole role,
        boolean enabled,
        String bio,
        String avatarUrl,
        String location,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserSummaryDto from(UserEntity user) {
        return new UserSummaryDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getBio(),
                user.getAvatarUrl(),
                user.getLocation(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
