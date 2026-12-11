package com.hackorbit.research;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchSourceRepository extends JpaRepository<ResearchSourceEntity, UUID> {
    List<ResearchSourceEntity> findByReportId(UUID reportId);
    void deleteByReportId(UUID reportId);
}
