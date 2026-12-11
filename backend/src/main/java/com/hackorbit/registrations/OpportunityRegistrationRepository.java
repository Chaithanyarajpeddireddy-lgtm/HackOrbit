package com.hackorbit.registrations;

import com.hackorbit.opportunities.model.OpportunityType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityRegistrationRepository extends JpaRepository<OpportunityRegistrationEntity, UUID> {

    Optional<OpportunityRegistrationEntity> findByUserIdAndOpportunityId(UUID userId, UUID opportunityId);

    List<OpportunityRegistrationEntity> findByUserIdOrderBySubmittedAtDesc(UUID userId);

    List<OpportunityRegistrationEntity> findByUserIdAndOpportunityOpportunityTypeAndStatusNotOrderBySubmittedAtDesc(
            UUID userId, OpportunityType type, ApplicationStatus excludedStatus);
}
