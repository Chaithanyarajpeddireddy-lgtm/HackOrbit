package com.hackorbit.roadmaps;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapTaskRepository extends JpaRepository<RoadmapTaskEntity, UUID> {
    List<RoadmapTaskEntity> findByStageIdOrderByTaskOrderAsc(UUID stageId);
    List<RoadmapTaskEntity> findByStageIdInOrderByTaskOrderAsc(List<UUID> stageIds);
}
