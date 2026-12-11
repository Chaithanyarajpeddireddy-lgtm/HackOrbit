package com.hackorbit.skills;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSkillRepository extends JpaRepository<UserSkillEntity, UUID> {

    List<UserSkillEntity> findByUserIdOrderByCreatedAtAsc(UUID userId);

    Optional<UserSkillEntity> findByUserIdAndSkillId(UUID userId, UUID skillId);

    void deleteByUserIdAndSkillId(UUID userId, UUID skillId);
}
