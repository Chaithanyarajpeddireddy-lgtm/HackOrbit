package com.hackorbit.opportunities.service;

import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.opportunities.dto.GlobeMarkerDto;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.model.OpportunityEntity;
import org.springframework.stereotype.Component;

@Component
public class OpportunityMapper {

    private final JsonSupport jsonSupport;

    public OpportunityMapper(JsonSupport jsonSupport) {
        this.jsonSupport = jsonSupport;
    }

    public OpportunitySummaryDto toSummary(OpportunityEntity entity) {
        boolean verifiedCoords = entity.isCoordinatesVerified()
                && entity.getLatitude() != null
                && entity.getLongitude() != null;
        return new OpportunitySummaryDto(
                entity.getId(),
                entity.getOpportunityType(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getOfficialUrl(),
                entity.getRegistrationUrl(),
                entity.getEventStatus(),
                entity.getRegistrationStatus(),
                entity.getParticipationMode(),
                entity.getCountryCode(),
                entity.getCountryName(),
                entity.getCity(),
                verifiedCoords ? entity.getLatitude() : null,
                verifiedCoords ? entity.getLongitude() : null,
                verifiedCoords,
                entity.getRegistrationDeadline(),
                entity.getEventStart(),
                entity.getEventEnd(),
                entity.getPrizeAmount(),
                entity.getPrizeCurrency(),
                entity.getLastVerifiedAt(),
                entity.getVerificationStatus()
        );
    }

    public OpportunityDetailDto toDetail(OpportunityEntity entity) {
        boolean verifiedCoords = entity.isCoordinatesVerified()
                && entity.getLatitude() != null
                && entity.getLongitude() != null;
        return new OpportunityDetailDto(
                entity.getId(),
                entity.getOpportunityType(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getOfficialUrl(),
                entity.getRegistrationUrl(),
                entity.getEventStatus(),
                entity.getRegistrationStatus(),
                entity.getParticipationMode(),
                entity.getCountryCode(),
                entity.getCountryName(),
                entity.getCity(),
                entity.getVenue(),
                verifiedCoords ? entity.getLatitude() : null,
                verifiedCoords ? entity.getLongitude() : null,
                verifiedCoords,
                entity.getRegistrationStart(),
                entity.getRegistrationDeadline(),
                entity.getEventStart(),
                entity.getEventEnd(),
                entity.getPrizeAmount(),
                entity.getPrizeCurrency(),
                jsonSupport.readMap(entity.getEligibilityJson()),
                entity.getTeamSizeMin(),
                entity.getTeamSizeMax(),
                jsonSupport.readStringList(entity.getJudgingCriteriaJson()),
                jsonSupport.readStringList(entity.getRequiredSkillsJson()),
                entity.getLastVerifiedAt(),
                entity.getVerificationStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public GlobeMarkerDto toGlobeMarker(OpportunityEntity entity, boolean includeCoords) {
        return new GlobeMarkerDto(
                entity.getId(),
                entity.getOpportunityType(),
                entity.getTitle(),
                includeCoords ? entity.getLatitude() : null,
                includeCoords ? entity.getLongitude() : null,
                entity.getParticipationMode(),
                entity.getCountryCode(),
                entity.getEventStatus(),
                entity.getRegistrationStatus(),
                entity.getCategory()
        );
    }
}
