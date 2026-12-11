package com.hackorbit.research;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchReportRepository extends JpaRepository<ResearchReportEntity, UUID> {
    List<ResearchReportEntity> findByOpportunityIdOrderByCreatedAtDesc(UUID opportunityId);
}
