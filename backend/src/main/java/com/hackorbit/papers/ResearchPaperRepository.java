package com.hackorbit.papers;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchPaperRepository extends JpaRepository<ResearchPaperEntity, UUID> {
    List<ResearchPaperEntity> findByProblemStatementIdOrderByCreatedAtAsc(UUID problemStatementId);
    void deleteByProblemStatementId(UUID problemStatementId);
}
