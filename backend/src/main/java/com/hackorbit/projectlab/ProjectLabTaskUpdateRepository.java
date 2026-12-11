package com.hackorbit.projectlab;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectLabTaskUpdateRepository extends JpaRepository<ProjectLabTaskUpdateEntity, UUID> {
    List<ProjectLabTaskUpdateEntity> findBySessionId(UUID sessionId);
    Optional<ProjectLabTaskUpdateEntity> findBySessionIdAndRoadmapTaskId(UUID sessionId, UUID roadmapTaskId);
}
