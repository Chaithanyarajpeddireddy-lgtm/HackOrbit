package com.hackorbit.organizations;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityOrganizationRepository extends JpaRepository<OpportunityOrganizationEntity, UUID> {
    List<OpportunityOrganizationEntity> findByOpportunityId(UUID opportunityId);
}
