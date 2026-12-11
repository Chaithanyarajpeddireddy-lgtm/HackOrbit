package com.hackorbit.projectlab;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectLabSessionRepository extends JpaRepository<ProjectLabSessionEntity, UUID> {
    List<ProjectLabSessionEntity> findByUserIdOrderByUpdatedAtDesc(UUID userId);
    List<ProjectLabSessionEntity> findByRoadmapId(UUID roadmapId);
}
