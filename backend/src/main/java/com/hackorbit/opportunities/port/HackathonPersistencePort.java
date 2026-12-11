package com.hackorbit.opportunities.port;

import com.hackorbit.opportunities.model.OpportunityEntity;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Clean service boundary exposed to Role 3 (Discovery & External API Integration)
 * so adapters never mutate core entities or bypass change-history tracking directly.
 */
public interface HackathonPersistencePort {

    Optional<OpportunityEntity> findByExternalSource(UUID sourceId, String externalEventId);

    OpportunityEntity upsertOpportunity(
            OpportunityEntity candidate,
            UUID sourceId,
            String sourceUrl,
            String externalEventId,
            Instant extractedAt,
            double confidence,
            boolean isOfficialSource
    );

    void recordFieldChange(UUID opportunityId, String fieldName, String oldValue, String newValue, String sourceUrl);
}
