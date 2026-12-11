package com.hackorbit.problems;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemStatementRepository extends JpaRepository<ProblemStatementEntity, UUID> {
    List<ProblemStatementEntity> findByOpportunityIdOrderByCreatedAtAsc(UUID opportunityId);
}
