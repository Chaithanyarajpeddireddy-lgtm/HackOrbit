package com.hackorbit.roadmaps;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapStageRepository extends JpaRepository<RoadmapStageEntity, UUID> {
    List<RoadmapStageEntity> findByRoadmapIdOrderByStageOrderAsc(UUID roadmapId);
    void deleteByRoadmapId(UUID roadmapId);
}
