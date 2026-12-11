package com.hackorbit.skills;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<SkillEntity, UUID> {

    Optional<SkillEntity> findBySlugIgnoreCase(String slug);

    List<SkillEntity> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByNameAsc(
            String name, String category);

    List<SkillEntity> findAllByOrderByNameAsc();
}
