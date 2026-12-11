package com.hackorbit.opportunities.repository;

import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.OpportunityType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OpportunityRepository
        extends JpaRepository<OpportunityEntity, UUID>, JpaSpecificationExecutor<OpportunityEntity> {

    List<OpportunityEntity> findByOpportunityTypeOrderByRegistrationDeadlineAsc(OpportunityType opportunityType);

    Page<OpportunityEntity> findByOpportunityTypeAndRegistrationDeadlineAfterOrderByRegistrationDeadlineAsc(
            OpportunityType opportunityType, Instant after, Pageable pageable);

    Page<OpportunityEntity> findByOpportunityTypeOrderByUpdatedAtDesc(
            OpportunityType opportunityType, Pageable pageable);

    @Query("SELECT DISTINCT o.countryCode, o.countryName FROM OpportunityEntity o WHERE o.countryCode IS NOT NULL ORDER BY o.countryName ASC")
    List<Object[]> findDistinctCountries();

    @Query("SELECT DISTINCT o.category FROM OpportunityEntity o ORDER BY o.category ASC")
    List<String> findDistinctCategories();

    @Query("SELECT o FROM OpportunityEntity o WHERE (:type IS NULL OR o.opportunityType = :type) AND o.normalizedTitle = :normalizedTitle")
    List<OpportunityEntity> findByTypeAndNormalizedTitle(
            @Param("type") OpportunityType type,
            @Param("normalizedTitle") String normalizedTitle);
}
