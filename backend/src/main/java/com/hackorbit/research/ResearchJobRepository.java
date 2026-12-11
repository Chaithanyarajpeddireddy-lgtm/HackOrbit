package com.hackorbit.research;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchJobRepository extends JpaRepository<ResearchJobEntity, UUID> {
    List<ResearchJobEntity> findAllByOrderByCreatedAtDesc();
}
