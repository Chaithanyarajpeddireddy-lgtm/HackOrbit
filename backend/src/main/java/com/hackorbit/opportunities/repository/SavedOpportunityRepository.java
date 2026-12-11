package com.hackorbit.opportunities.repository;

import com.hackorbit.opportunities.model.SavedOpportunityEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedOpportunityRepository extends JpaRepository<SavedOpportunityEntity, UUID> {

    List<SavedOpportunityEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<SavedOpportunityEntity> findByOpportunityId(UUID opportunityId);

    Optional<SavedOpportunityEntity> findByUserIdAndOpportunityId(UUID userId, UUID opportunityId);

    boolean existsByUserIdAndOpportunityId(UUID userId, UUID opportunityId);

    void deleteByUserIdAndOpportunityId(UUID userId, UUID opportunityId);
}
