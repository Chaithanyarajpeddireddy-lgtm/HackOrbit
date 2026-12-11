package com.hackorbit.admin.dto;

import com.hackorbit.admin.DuplicateReviewItemEntity;
import java.time.Instant;
import java.util.UUID;

public record DuplicateReviewItemDto(
        UUID id,
        UUID sourceId,
        String candidateTitle,
        String candidateUrl,
        String candidatePayloadJson,
        UUID matchedOpportunityId,
        double similarityScore,
        String status,
        UUID reviewedBy,
        Instant reviewedAt,
        Instant createdAt
) {
    public static DuplicateReviewItemDto from(DuplicateReviewItemEntity e) {
        return new DuplicateReviewItemDto(
                e.getId(),
                e.getSourceId(),
                e.getCandidateTitle(),
                e.getCandidateUrl(),
                e.getCandidatePayloadJson(),
                e.getMatchedOpportunityId(),
                e.getSimilarityScore(),
                e.getStatus(),
                e.getReviewedBy(),
                e.getReviewedAt(),
                e.getCreatedAt()
        );
    }
}
