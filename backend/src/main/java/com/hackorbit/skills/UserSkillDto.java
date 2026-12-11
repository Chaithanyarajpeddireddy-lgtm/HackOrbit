package com.hackorbit.skills;

import java.time.Instant;
import java.util.UUID;

public record UserSkillDto(
        UUID id,
        UUID skillId,
        String name,
        String slug,
        String category,
        String proficiencyLevel,
        Instant addedAt
) {
    public static UserSkillDto from(UserSkillEntity entity) {
        return new UserSkillDto(
                entity.getId(),
                entity.getSkill().getId(),
                entity.getSkill().getName(),
                entity.getSkill().getSlug(),
                entity.getSkill().getCategory(),
                entity.getProficiencyLevel(),
                entity.getCreatedAt()
        );
    }
}
