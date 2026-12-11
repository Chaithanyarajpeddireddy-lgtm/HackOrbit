package com.hackorbit.opportunities.repository;

import com.hackorbit.opportunities.model.EventChangeHistoryEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventChangeHistoryRepository extends JpaRepository<EventChangeHistoryEntity, UUID> {
    List<EventChangeHistoryEntity> findByOpportunityIdOrderByChangedAtDesc(UUID opportunityId);
}
