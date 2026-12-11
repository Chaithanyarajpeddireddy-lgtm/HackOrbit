package com.hackorbit.opportunities.repository;

import com.hackorbit.opportunities.model.EventSourceEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventSourceRepository extends JpaRepository<EventSourceEntity, UUID> {

    List<EventSourceEntity> findByOpportunityIdOrderByOfficialSourceDescLastSeenAtDesc(UUID opportunityId);

    Optional<EventSourceEntity> findBySourceIdAndExternalEventId(UUID sourceId, String externalEventId);

    List<EventSourceEntity> findBySourceId(UUID sourceId);
}
