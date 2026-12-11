package com.hackorbit.users;

import java.time.Instant;
import java.util.UUID;

public record UserSummaryDto(
        UUID id,
        String name,
        String email,
        UserRole role,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserSummaryDto from(UserEntity user) {
        return new UserSummaryDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
