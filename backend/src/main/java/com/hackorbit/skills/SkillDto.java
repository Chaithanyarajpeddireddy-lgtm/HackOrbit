package com.hackorbit.skills;

import java.util.UUID;

public record SkillDto(UUID id, String name, String slug, String category) {
    public static SkillDto from(SkillEntity entity) {
        return new SkillDto(entity.getId(), entity.getName(), entity.getSlug(), entity.getCategory());
    }
}
