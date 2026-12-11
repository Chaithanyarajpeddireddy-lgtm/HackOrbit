package com.hackorbit.skills;

import jakarta.validation.constraints.Size;
import java.util.UUID;

public record AddUserSkillRequest(
        UUID skillId,
        @Size(max = 100) String name,
        @Size(max = 80) String category,
        @Size(max = 32) String proficiencyLevel
) {}
