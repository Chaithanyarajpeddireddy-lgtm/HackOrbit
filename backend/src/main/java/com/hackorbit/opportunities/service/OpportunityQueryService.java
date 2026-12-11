package com.hackorbit.opportunities.service;

import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.opportunities.dto.ChangeHistoryDto;
import com.hackorbit.opportunities.dto.EventSourceDto;
import com.hackorbit.opportunities.dto.ExploreFiltersDto;
import com.hackorbit.opportunities.dto.ExploreFiltersDto.CountryOption;
import com.hackorbit.opportunities.dto.GlobeMarkerDto;
import com.hackorbit.opportunities.dto.GlobeResponseDto;
import com.hackorbit.opportunities.dto.LinkedOrganizationDto;
import com.hackorbit.opportunities.dto.LinkedPersonDto;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunityFilterRequest;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.dto.ProblemStatementDto;
import com.hackorbit.opportunities.model.EventChangeHistoryEntity;
import com.hackorbit.opportunities.model.EventSourceEntity;
import com.hackorbit.opportunities.model.EventStatus;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.model.ParticipationMode;
import com.hackorbit.opportunities.model.RegistrationStatus;
import com.hackorbit.opportunities.model.SourceEntity;
import com.hackorbit.opportunities.port.HackathonPersistencePort;
import com.hackorbit.opportunities.repository.EventChangeHistoryRepository;
import com.hackorbit.opportunities.repository.EventSourceRepository;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.opportunities.repository.SourceRepository;
import com.hackorbit.organizations.OpportunityOrganizationRepository;
import com.hackorbit.people.OpportunityPersonRepository;
import com.hackorbit.problems.ProblemStatementRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpportunityQueryService implements HackathonPersistencePort {

    private final OpportunityRepository opportunityRepository;
    private final SourceRepository sourceRepository;
    private final EventSourceRepository eventSourceRepository;
    private final EventChangeHistoryRepository changeHistoryRepository;
    private final OpportunityOrganizationRepository opportunityOrganizationRepository;
    private final OpportunityPersonRepository opportunityPersonRepository;
    private final ProblemStatementRepository problemStatementRepository;
    private final OpportunityMapper mapper;

    public OpportunityQueryService(
            OpportunityRepository opportunityRepository,
            SourceRepository sourceRepository,
            EventSourceRepository eventSourceRepository,
            EventChangeHistoryRepository changeHistoryRepository,
            OpportunityOrganizationRepository opportunityOrganizationRepository,
            OpportunityPersonRepository opportunityPersonRepository,
            ProblemStatementRepository problemStatementRepository,
            OpportunityMapper mapper
    ) {
        this.opportunityRepository = opportunityRepository;
        this.sourceRepository = sourceRepository;
        this.eventSourceRepository = eventSourceRepository;
        this.changeHistoryRepository = changeHistoryRepository;
        this.opportunityOrganizationRepository = opportunityOrganizationRepository;
        this.opportunityPersonRepository = opportunityPersonRepository;
        this.problemStatementRepository = problemStatementRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OpportunitySummaryDto> search(
            OpportunityFilterRequest filter,
            int page,
            int size,
            String sortParam
    ) {
        Set<UUID> sourceIds = resolveSourceFilter(filter.sourceId());
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 100),
                resolveSort(sortParam)
        );
        Page<OpportunitySummaryDto> result = opportunityRepository
                .findAll(OpportunitySpecification.matching(filter, sourceIds), pageable)
                .map(mapper::toSummary);
        return PageResponseDto.from(result);
    }

    @Transactional(readOnly = true)
    public OpportunityDetailDto getDetail(UUID id, OpportunityType expectedType) {
        OpportunityEntity entity = findEntityOrThrow(id, expectedType);
        return mapper.toDetail(entity);
    }

    @Transactional(readOnly = true)
    public OpportunityEntity findEntityOrThrow(UUID id, OpportunityType expectedType) {
        OpportunityEntity entity = opportunityRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found"));
        if (expectedType != null && entity.getOpportunityType() != expectedType) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, expectedType.name() + " not found");
        }
        return entity;
    }

    @Transactional(readOnly = true)
    public List<EventSourceDto> getSources(UUID opportunityId) {
        findEntityOrThrow(opportunityId, null);
        return eventSourceRepository.findByOpportunityIdOrderByOfficialSourceDescLastSeenAtDesc(opportunityId)
                .stream()
                .map(es -> new EventSourceDto(
                        es.getId(),
                        es.getSource().getId(),
                        es.getSource().getName(),
                        es.getSource().getSourceType(),
                        es.getSourceUrl(),
                        es.getExternalEventId(),
                        es.getFirstSeenAt(),
                        es.getLastSeenAt(),
                        es.getExtractedAt(),
                        es.getSourceConfidence(),
                        es.isOfficialSource()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChangeHistoryDto> getChangeHistory(UUID opportunityId) {
        findEntityOrThrow(opportunityId, null);
        return changeHistoryRepository.findByOpportunityIdOrderByChangedAtDesc(opportunityId)
                .stream()
                .map(ch -> new ChangeHistoryDto(
                        ch.getId(),
                        ch.getFieldName(),
                        ch.getOldValue(),
                        ch.getNewValue(),
                        ch.getSourceUrl(),
                        ch.getChangedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LinkedOrganizationDto> getOrganizations(UUID opportunityId) {
        findEntityOrThrow(opportunityId, null);
        return opportunityOrganizationRepository.findByOpportunityId(opportunityId).stream()
                .map(link -> new LinkedOrganizationDto(
                        link.getOrganization().getId(),
                        link.getOrganization().getName(),
                        link.getOrganization().getWebsite(),
                        link.getOrganization().getDescription(),
                        link.getOrganization().getIndustry(),
                        link.getRelationshipType(),
                        link.getOrganization().getProfileStatus()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LinkedPersonDto> getPeople(UUID opportunityId) {
        findEntityOrThrow(opportunityId, null);
        return opportunityPersonRepository.findByOpportunityId(opportunityId).stream()
                .map(link -> new LinkedPersonDto(
                        link.getPerson().getId(),
                        link.getPerson().getName(),
                        link.getPerson().getProfessionalTitle(),
                        link.getPerson().getBiography(),
                        link.getPerson().getOrganizationName(),
                        link.getPerson().getPublicProfileUrl(),
                        link.getEventRole()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProblemStatementDto> getProblems(UUID opportunityId) {
        findEntityOrThrow(opportunityId, null);
        return problemStatementRepository.findByOpportunityIdOrderByCreatedAtAsc(opportunityId).stream()
                .map(p -> new ProblemStatementDto(
                        p.getId(),
                        p.getOpportunityId(),
                        p.getTitle(),
                        p.getOfficialDescription(),
                        p.getNormalizedDescription(),
                        p.getCategory(),
                        p.getTrackName(),
                        p.getSourceUrl(),
                        p.getVerificationStatus(),
                        p.getCreatedAt(),
                        p.getUpdatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OpportunitySummaryDto> getUpcomingHackathons(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50));
        Page<OpportunitySummaryDto> result = opportunityRepository
                .findByOpportunityTypeAndRegistrationDeadlineAfterOrderByRegistrationDeadlineAsc(
                        OpportunityType.HACKATHON,
                        Instant.now().minus(1, ChronoUnit.DAYS),
                        pageable
                )
                .map(mapper::toSummary);
        return PageResponseDto.from(result);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OpportunitySummaryDto> getRecentlyUpdatedHackathons(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50));
        Page<OpportunitySummaryDto> result = opportunityRepository
                .findByOpportunityTypeOrderByUpdatedAtDesc(OpportunityType.HACKATHON, pageable)
                .map(mapper::toSummary);
        return PageResponseDto.from(result);
    }

    @Transactional(readOnly = true)
    public GlobeResponseDto getGlobeData(OpportunityFilterRequest filter) {
        Set<UUID> sourceIds = resolveSourceFilter(filter.sourceId());
        List<OpportunityEntity> matches = opportunityRepository.findAll(
                OpportunitySpecification.matching(filter, sourceIds),
                Sort.by(Sort.Direction.ASC, "registrationDeadline")
        );

        List<GlobeMarkerDto> physical = new ArrayList<>();
        List<GlobeMarkerDto> online = new ArrayList<>();
        List<GlobeMarkerDto> unlocated = new ArrayList<>();

        for (OpportunityEntity opp : matches) {
            boolean hasVerifiedCoords = opp.isCoordinatesVerified()
                    && opp.getLatitude() != null
                    && opp.getLongitude() != null;
            if (hasVerifiedCoords) {
                physical.add(mapper.toGlobeMarker(opp, true));
            } else if (opp.getParticipationMode() == ParticipationMode.ONLINE) {
                online.add(mapper.toGlobeMarker(opp, false));
            } else {
                unlocated.add(mapper.toGlobeMarker(opp, false));
            }
        }

        Map<String, Object> filtersApplied = new LinkedHashMap<>();
        filtersApplied.put("country", filter.country());
        filtersApplied.put("mode", filter.mode() != null ? filter.mode().name() : null);
        filtersApplied.put("eventType", filter.eventType() != null ? filter.eventType().name() : null);
        filtersApplied.put("category", filter.category());

        return new GlobeResponseDto(physical, online, unlocated, matches.size(), filtersApplied);
    }

    @Transactional(readOnly = true)
    public ExploreFiltersDto getExploreFilters() {
        List<CountryOption> countries = opportunityRepository.findDistinctCountries().stream()
                .map(row -> new CountryOption((String) row[0], (String) row[1]))
                .toList();
        List<String> categories = opportunityRepository.findDistinctCategories();
        return new ExploreFiltersDto(
                countries,
                categories,
                Arrays.stream(OpportunityType.values()).map(Enum::name).toList(),
                Arrays.stream(ParticipationMode.values()).map(Enum::name).toList(),
                Arrays.stream(RegistrationStatus.values()).map(Enum::name).toList(),
                Arrays.stream(EventStatus.values()).map(Enum::name).toList()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OpportunityEntity> findByExternalSource(UUID sourceId, String externalEventId) {
        return eventSourceRepository.findBySourceIdAndExternalEventId(sourceId, externalEventId)
                .flatMap(es -> opportunityRepository.findById(es.getOpportunityId()));
    }

    @Override
    @Transactional
    public OpportunityEntity upsertOpportunity(
            OpportunityEntity candidate,
            UUID sourceId,
            String sourceUrl,
            String externalEventId,
            Instant extractedAt,
            double confidence,
            boolean isOfficialSource
    ) {
        SourceEntity source = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Source not found"));
        OpportunityEntity saved = opportunityRepository.save(candidate);
        if (eventSourceRepository.findBySourceIdAndExternalEventId(sourceId, externalEventId).isEmpty()) {
            Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            eventSourceRepository.save(new EventSourceEntity(
                    UUID.randomUUID(),
                    saved.getId(),
                    source,
                    sourceUrl,
                    externalEventId,
                    now,
                    now,
                    extractedAt != null ? extractedAt : now,
                    confidence,
                    isOfficialSource
            ));
        }
        return saved;
    }

    @Override
    @Transactional
    public void recordFieldChange(UUID opportunityId, String fieldName, String oldValue, String newValue, String sourceUrl) {
        changeHistoryRepository.save(new EventChangeHistoryEntity(
                UUID.randomUUID(),
                opportunityId,
                fieldName,
                oldValue,
                newValue,
                sourceUrl,
                Instant.now().truncatedTo(ChronoUnit.SECONDS)
        ));
    }

    private Set<UUID> resolveSourceFilter(UUID sourceId) {
        if (sourceId == null) {
            return null;
        }
        return eventSourceRepository.findBySourceId(sourceId).stream()
                .map(EventSourceEntity::getOpportunityId)
                .collect(Collectors.toSet());
    }

    private Sort resolveSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Order.asc("registrationDeadline"), Sort.Order.desc("updatedAt"));
        }
        return switch (sortParam.trim().toLowerCase(Locale.ROOT)) {
            case "recent", "updated" -> Sort.by(Sort.Direction.DESC, "updatedAt");
            case "prize", "prize_desc" -> Sort.by(Sort.Direction.DESC, "prizeAmount");
            case "deadline", "deadline_asc" -> Sort.by(Sort.Direction.ASC, "registrationDeadline");
            case "title" -> Sort.by(Sort.Direction.ASC, "title");
            default -> Sort.by(Sort.Order.asc("registrationDeadline"), Sort.Order.desc("updatedAt"));
        };
    }
}
