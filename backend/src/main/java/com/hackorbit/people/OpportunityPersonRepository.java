package com.hackorbit.people;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityPersonRepository extends JpaRepository<OpportunityPersonEntity, UUID> {
    List<OpportunityPersonEntity> findByOpportunityId(UUID opportunityId);
}
