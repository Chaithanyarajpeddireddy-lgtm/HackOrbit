package com.hackorbit.problems;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemAnalysisRepository extends JpaRepository<ProblemAnalysisEntity, UUID> {
    Optional<ProblemAnalysisEntity> findByProblemStatementId(UUID problemStatementId);
}
