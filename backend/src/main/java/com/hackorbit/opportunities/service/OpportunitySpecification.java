package com.hackorbit.opportunities.service;

import com.hackorbit.opportunities.dto.OpportunityFilterRequest;
import com.hackorbit.opportunities.model.OpportunityEntity;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class OpportunitySpecification {

    private OpportunitySpecification() {}

    public static Specification<OpportunityEntity> matching(
            OpportunityFilterRequest filter,
            Set<UUID> sourceFilteredIds
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.eventType() != null) {
                predicates.add(cb.equal(root.get("opportunityType"), filter.eventType()));
            }
            if (filter.q() != null && !filter.q().isBlank()) {
                String pattern = "%" + filter.q().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("category")), pattern)
                ));
            }
            if (filter.country() != null && !filter.country().isBlank()) {
                String c = filter.country().trim().toLowerCase(Locale.ROOT);
                predicates.add(cb.or(
                        cb.equal(cb.lower(root.get("countryCode")), c),
                        cb.like(cb.lower(root.get("countryName")), "%" + c + "%")
                ));
            }
            String loc = filter.location() != null && !filter.location().isBlank()
                    ? filter.location()
                    : filter.region();
            if (loc != null && !loc.isBlank()) {
                String pattern = "%" + loc.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("countryName")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern),
                        cb.like(cb.lower(root.get("venue")), pattern),
                        cb.like(cb.lower(root.get("eligibilityJson")), pattern)
                ));
            }
            if (filter.mode() != null) {
                predicates.add(cb.equal(root.get("participationMode"), filter.mode()));
            }
            if (filter.category() != null && !filter.category().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), filter.category().trim().toLowerCase(Locale.ROOT)));
            }
            if (filter.skill() != null && !filter.skill().isBlank()) {
                String pattern = "%" + filter.skill().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("requiredSkillsJson")), pattern));
            }
            if (filter.eligibility() != null && !filter.eligibility().isBlank()) {
                String pattern = "%" + filter.eligibility().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("eligibilityJson")), pattern));
            }
            if (filter.registrationStatus() != null) {
                predicates.add(cb.equal(root.get("registrationStatus"), filter.registrationStatus()));
            }
            if (filter.eventStatus() != null) {
                predicates.add(cb.equal(root.get("eventStatus"), filter.eventStatus()));
            }
            if (filter.from() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("eventStart"), filter.from()));
            }
            if (filter.to() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("registrationDeadline"), filter.to()));
            }
            if (filter.minPrize() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("prizeAmount"), filter.minPrize()));
            }
            if (filter.maxPrize() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("prizeAmount"), filter.maxPrize()));
            }
            if (sourceFilteredIds != null) {
                if (sourceFilteredIds.isEmpty()) {
                    predicates.add(cb.disjunction());
                } else {
                    predicates.add(root.get("id").in(sourceFilteredIds));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
