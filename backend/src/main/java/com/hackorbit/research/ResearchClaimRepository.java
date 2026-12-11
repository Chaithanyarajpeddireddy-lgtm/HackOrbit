package com.hackorbit.research;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchClaimRepository extends JpaRepository<ResearchClaimEntity, UUID> {
    List<ResearchClaimEntity> findByReportId(UUID reportId);
    void deleteByReportId(UUID reportId);
}
