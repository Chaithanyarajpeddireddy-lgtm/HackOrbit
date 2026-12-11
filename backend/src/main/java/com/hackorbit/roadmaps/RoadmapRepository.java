package com.hackorbit.roadmaps;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapRepository extends JpaRepository<RoadmapEntity, UUID> {
    List<RoadmapEntity> findByUserIdOrderByUpdatedAtDesc(UUID userId);
}
