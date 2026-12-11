package com.hackorbit.projectlab;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectLabMessageRepository extends JpaRepository<ProjectLabMessageEntity, UUID> {
    List<ProjectLabMessageEntity> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);
}
