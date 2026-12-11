package com.hackorbit.admin;

import com.hackorbit.admin.dto.AdminAuditLogDto;
import com.hackorbit.admin.dto.AdminDashboardDto;
import com.hackorbit.admin.dto.AdminOpportunityRequest;
import com.hackorbit.admin.dto.AdminResearchJobDto;
import com.hackorbit.admin.dto.AdminSourceDto;
import com.hackorbit.admin.dto.AdminSourceRequest;
import com.hackorbit.admin.dto.DiscoveryJobDto;
import com.hackorbit.admin.dto.DiscoveryStatsDto;
import com.hackorbit.admin.dto.DuplicateReviewItemDto;
import com.hackorbit.admin.dto.PatchAdminOpportunityRequest;
import com.hackorbit.admin.dto.PatchAdminSourceRequest;
import com.hackorbit.admin.dto.RunDiscoveryRequest;
import com.hackorbit.admin.dto.SourceHealthDto;
import com.hackorbit.admin.dto.UpdateAdminUserRequest;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.notifications.NotificationService;
import com.hackorbit.notifications.NotificationType;
import com.hackorbit.opportunities.dto.OpportunityDetailDto;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.model.EventStatus;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.model.ParticipationMode;
import com.hackorbit.opportunities.model.RegistrationStatus;
import com.hackorbit.opportunities.model.SourceEntity;
import com.hackorbit.opportunities.model.VerificationStatus;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.opportunities.repository.SourceRepository;
import com.hackorbit.opportunities.service.OpportunityMapper;
import com.hackorbit.registrations.ApplicationStatus;
import com.hackorbit.registrations.OpportunityRegistrationRepository;
import com.hackorbit.registrations.RegistrationService;
import com.hackorbit.registrations.dto.RegistrationDto;
import com.hackorbit.research.ResearchJobRepository;
import com.hackorbit.users.UserEntity;
import com.hackorbit.users.UserRepository;
import com.hackorbit.users.UserRole;
import com.hackorbit.users.UserSummaryDto;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final OpportunityRepository opportunityRepository;
    private final OpportunityRegistrationRepository registrationRepository;
    private final SourceRepository sourceRepository;
    private final DiscoveryJobRepository discoveryJobRepository;
    private final DuplicateReviewRepository duplicateReviewRepository;
    private final ResearchJobRepository researchJobRepository;
    private final AdminAuditLogRepository auditLogRepository;
    private final OpportunityMapper opportunityMapper;
    private final RegistrationService registrationService;
    private final NotificationService notificationService;
    private final JsonSupport jsonSupport;

    public AdminService(
            UserRepository userRepository,
            OpportunityRepository opportunityRepository,
            OpportunityRegistrationRepository registrationRepository,
            SourceRepository sourceRepository,
            DiscoveryJobRepository discoveryJobRepository,
            DuplicateReviewRepository duplicateReviewRepository,
            ResearchJobRepository researchJobRepository,
            AdminAuditLogRepository auditLogRepository,
            OpportunityMapper opportunityMapper,
            RegistrationService registrationService,
            NotificationService notificationService,
            JsonSupport jsonSupport
    ) {
        this.userRepository = userRepository;
        this.opportunityRepository = opportunityRepository;
        this.registrationRepository = registrationRepository;
        this.sourceRepository = sourceRepository;
        this.discoveryJobRepository = discoveryJobRepository;
        this.duplicateReviewRepository = duplicateReviewRepository;
        this.researchJobRepository = researchJobRepository;
        this.auditLogRepository = auditLogRepository;
        this.opportunityMapper = opportunityMapper;
        this.registrationService = registrationService;
        this.notificationService = notificationService;
        this.jsonSupport = jsonSupport;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboard() {
        List<UserEntity> users = userRepository.findAll();
        long enabledUsers = users.stream().filter(UserEntity::isEnabled).count();
        long pendingRegistrations = registrationRepository.findAll().stream()
                .filter(r -> r.getStatus() == ApplicationStatus.PENDING)
                .count();
        List<SourceEntity> sources = sourceRepository.findAll();
        long enabledSources = sources.stream().filter(SourceEntity::isEnabled).count();

        return new AdminDashboardDto(
                users.size(),
                enabledUsers,
                opportunityRepository.count(),
                registrationRepository.count(),
                pendingRegistrations,
                sources.size(),
                enabledSources,
                duplicateReviewRepository.countByStatus("PENDING"),
                discoveryJobRepository.count(),
                researchJobRepository.count(),
                auditLogRepository.findTop50ByOrderByCreatedAtDesc().stream()
                        .map(AdminAuditLogDto::from)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public PageResponseDto<UserSummaryDto> listUsers(String q, UserRole role, Boolean enabled, int page, int size) {
        String query = q == null ? null : q.trim().toLowerCase(Locale.ROOT);
        List<UserSummaryDto> filtered = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .filter(u -> role == null || u.getRole() == role)
                .filter(u -> enabled == null || u.isEnabled() == enabled)
                .filter(u -> query == null || query.isBlank()
                        || u.getName().toLowerCase(Locale.ROOT).contains(query)
                        || u.getEmail().toLowerCase(Locale.ROOT).contains(query))
                .map(UserSummaryDto::from)
                .toList();
        return paginate(filtered, page, size);
    }

    @Transactional
    public UserSummaryDto updateUser(UUID adminUserId, UUID targetUserId, UpdateAdminUserRequest request) {
        UserEntity user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "User not found"));
        if (request == null) {
            return UserSummaryDto.from(user);
        }
        if (adminUserId.equals(targetUserId) && Boolean.FALSE.equals(request.enabled())) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "Admin cannot disable their own account");
        }
        if (request.role() != null) {
            user.setRole(request.role());
        }
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
        }
        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name().trim());
        }
        UserEntity saved = userRepository.save(user);
        recordAudit(adminUserId, "UPDATE_USER", "USER", saved.getId().toString(),
                "role=" + saved.getRole() + ", enabled=" + saved.isEnabled());
        return UserSummaryDto.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OpportunitySummaryDto> listOpportunities(OpportunityType type, String q, int page, int size) {
        String query = q == null ? null : q.trim().toLowerCase(Locale.ROOT);
        List<OpportunitySummaryDto> filtered = opportunityRepository
                .findAll(Sort.by(Sort.Direction.DESC, "updatedAt")).stream()
                .filter(o -> type == null || o.getOpportunityType() == type)
                .filter(o -> query == null || query.isBlank()
                        || o.getTitle().toLowerCase(Locale.ROOT).contains(query)
                        || o.getCategory().toLowerCase(Locale.ROOT).contains(query))
                .map(opportunityMapper::toSummary)
                .toList();
        return paginate(filtered, page, size);
    }

    @Transactional
    public OpportunityDetailDto createOpportunity(UUID adminUserId, AdminOpportunityRequest request) {
        VerificationStatus verification = request.verificationStatus() != null
                ? request.verificationStatus()
                : VerificationStatus.VERIFIED_OFFICIAL;
        OpportunityEntity entity = new OpportunityEntity(
                UUID.randomUUID(),
                request.opportunityType(),
                request.title().trim(),
                normalizeTitle(request.title()),
                request.description().trim(),
                request.category().trim(),
                request.officialUrl().trim(),
                request.eventStatus(),
                request.registrationStatus(),
                request.participationMode(),
                verification
        );
        entity.setRegistrationUrl(trimOrNull(request.registrationUrl()));
        entity.setCountryCode(upperOrNull(request.countryCode()));
        entity.setCountryName(trimOrNull(request.countryName()));
        entity.setCity(trimOrNull(request.city()));
        entity.setVenue(trimOrNull(request.venue()));
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
        entity.setCoordinatesVerified(Boolean.TRUE.equals(request.coordinatesVerified())
                && request.latitude() != null && request.longitude() != null);
        entity.setRegistrationStart(request.registrationStart());
        entity.setRegistrationDeadline(request.registrationDeadline());
        entity.setEventStart(request.eventStart());
        entity.setEventEnd(request.eventEnd());
        entity.setPrizeAmount(request.prizeAmount());
        entity.setPrizeCurrency(upperOrNull(request.prizeCurrency()));
        entity.setEligibilityJson(jsonSupport.writeJson(request.eligibility()));
        entity.setTeamSizeMin(request.teamSizeMin());
        entity.setTeamSizeMax(request.teamSizeMax());
        entity.setJudgingCriteriaJson(jsonSupport.writeJson(request.judgingCriteria()));
        entity.setRequiredSkillsJson(jsonSupport.writeJson(request.requiredSkills()));
        if (verification == VerificationStatus.VERIFIED_OFFICIAL) {
            entity.setLastVerifiedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        }
        OpportunityEntity saved = opportunityRepository.save(entity);
        recordAudit(adminUserId, "CREATE_OPPORTUNITY", "OPPORTUNITY", saved.getId().toString(), saved.getTitle());
        return opportunityMapper.toDetail(saved);
    }

    @Transactional
    public OpportunityDetailDto updateOpportunity(UUID adminUserId, UUID opportunityId, PatchAdminOpportunityRequest request) {
        OpportunityEntity entity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found"));
        if (request == null) {
            return opportunityMapper.toDetail(entity);
        }

        boolean materialChange = false;
        if (request.title() != null && !request.title().isBlank()) {
            entity.setTitle(request.title().trim());
            entity.setNormalizedTitle(normalizeTitle(request.title()));
        }
        if (request.description() != null && !request.description().isBlank()) {
            entity.setDescription(request.description().trim());
        }
        if (request.category() != null && !request.category().isBlank()) {
            entity.setCategory(request.category().trim());
        }
        if (request.officialUrl() != null && !request.officialUrl().isBlank()) {
            entity.setOfficialUrl(request.officialUrl().trim());
        }
        if (request.registrationUrl() != null) {
            entity.setRegistrationUrl(trimOrNull(request.registrationUrl()));
        }
        if (request.eventStatus() != null && request.eventStatus() != entity.getEventStatus()) {
            entity.setEventStatus(request.eventStatus());
            materialChange = true;
        }
        if (request.registrationStatus() != null && request.registrationStatus() != entity.getRegistrationStatus()) {
            entity.setRegistrationStatus(request.registrationStatus());
            materialChange = true;
        }
        if (request.participationMode() != null) {
            entity.setParticipationMode(request.participationMode());
        }
        if (request.countryCode() != null) entity.setCountryCode(upperOrNull(request.countryCode()));
        if (request.countryName() != null) entity.setCountryName(trimOrNull(request.countryName()));
        if (request.city() != null) entity.setCity(trimOrNull(request.city()));
        if (request.venue() != null) entity.setVenue(trimOrNull(request.venue()));
        if (request.latitude() != null) entity.setLatitude(request.latitude());
        if (request.longitude() != null) entity.setLongitude(request.longitude());
        if (request.coordinatesVerified() != null) {
            entity.setCoordinatesVerified(Boolean.TRUE.equals(request.coordinatesVerified())
                    && entity.getLatitude() != null && entity.getLongitude() != null);
        }
        if (request.registrationStart() != null) entity.setRegistrationStart(request.registrationStart());
        if (request.registrationDeadline() != null
                && !Objects.equals(request.registrationDeadline(), entity.getRegistrationDeadline())) {
            entity.setRegistrationDeadline(request.registrationDeadline());
            materialChange = true;
        }
        if (request.eventStart() != null && !Objects.equals(request.eventStart(), entity.getEventStart())) {
            entity.setEventStart(request.eventStart());
            materialChange = true;
        }
        if (request.eventEnd() != null) entity.setEventEnd(request.eventEnd());
        if (request.prizeAmount() != null) entity.setPrizeAmount(request.prizeAmount());
        if (request.prizeCurrency() != null) entity.setPrizeCurrency(upperOrNull(request.prizeCurrency()));
        if (request.eligibility() != null) entity.setEligibilityJson(jsonSupport.writeJson(request.eligibility()));
        if (request.teamSizeMin() != null) entity.setTeamSizeMin(request.teamSizeMin());
        if (request.teamSizeMax() != null) entity.setTeamSizeMax(request.teamSizeMax());
        if (request.judgingCriteria() != null) {
            entity.setJudgingCriteriaJson(jsonSupport.writeJson(request.judgingCriteria()));
        }
        if (request.requiredSkills() != null) {
            entity.setRequiredSkillsJson(jsonSupport.writeJson(request.requiredSkills()));
        }
        if (request.verificationStatus() != null) {
            entity.setVerificationStatus(request.verificationStatus());
            if (request.verificationStatus() == VerificationStatus.VERIFIED_OFFICIAL) {
                entity.setLastVerifiedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            }
        }

        OpportunityEntity saved = opportunityRepository.save(entity);
        recordAudit(adminUserId, "UPDATE_OPPORTUNITY", "OPPORTUNITY", saved.getId().toString(), saved.getTitle());

        if (materialChange) {
            NotificationType alertType = request.registrationDeadline() != null
                    ? NotificationType.DEADLINE_ALERT
                    : NotificationType.OPPORTUNITY_UPDATE;
            notificationService.notifySavedUsers(
                    saved.getId(),
                    "Updated: " + saved.getTitle(),
                    "Schedule or registration details were updated for your saved event.",
                    alertType
            );
        }
        return opportunityMapper.toDetail(saved);
    }

    @Transactional
    public void deleteOpportunity(UUID adminUserId, UUID opportunityId) {
        OpportunityEntity entity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found"));
        String title = entity.getTitle();
        opportunityRepository.delete(entity);
        recordAudit(adminUserId, "DELETE_OPPORTUNITY", "OPPORTUNITY", opportunityId.toString(), title);
    }

    @Transactional
    public RegistrationDto reviewRegistration(UUID adminUserId, UUID registrationId, ApplicationStatus status) {
        RegistrationDto dto = registrationService.updateStatusByAdmin(registrationId, status);
        recordAudit(adminUserId, "REVIEW_REGISTRATION", "REGISTRATION", registrationId.toString(),
                "status=" + status.name());
        return dto;
    }

    // --- Sources (Admin management) ---

    @Transactional(readOnly = true)
    public AdminSourceDto getSource(UUID sourceId) {
        return AdminSourceDto.from(findSourceOrThrow(sourceId));
    }

    @Transactional
    public AdminSourceDto createSource(UUID adminUserId, AdminSourceRequest request) {
        SourceEntity source = new SourceEntity(
                UUID.randomUUID(),
                request.name().trim(),
                request.baseUrl().trim(),
                request.sourceType().trim().toUpperCase(Locale.ROOT),
                request.accessMethod().trim().toUpperCase(Locale.ROOT),
                trimOrNull(request.termsUrl()),
                request.enabled() == null || request.enabled(),
                trimOrNull(request.rateLimitPolicy()),
                request.healthStatus() != null && !request.healthStatus().isBlank()
                        ? request.healthStatus().trim().toUpperCase(Locale.ROOT)
                        : "HEALTHY"
        );
        SourceEntity saved = sourceRepository.save(source);
        recordAudit(adminUserId, "CREATE_SOURCE", "SOURCE", saved.getId().toString(), saved.getName());
        return AdminSourceDto.from(saved);
    }

    @Transactional
    public AdminSourceDto updateSource(UUID adminUserId, UUID sourceId, PatchAdminSourceRequest request) {
        SourceEntity source = findSourceOrThrow(sourceId);
        if (request != null) {
            if (request.name() != null && !request.name().isBlank()) source.setName(request.name().trim());
            if (request.baseUrl() != null && !request.baseUrl().isBlank()) source.setBaseUrl(request.baseUrl().trim());
            if (request.sourceType() != null && !request.sourceType().isBlank()) {
                source.setSourceType(request.sourceType().trim().toUpperCase(Locale.ROOT));
            }
            if (request.accessMethod() != null && !request.accessMethod().isBlank()) {
                source.setAccessMethod(request.accessMethod().trim().toUpperCase(Locale.ROOT));
            }
            if (request.termsUrl() != null) source.setTermsUrl(trimOrNull(request.termsUrl()));
            if (request.enabled() != null) source.setEnabled(request.enabled());
            if (request.rateLimitPolicy() != null) source.setRateLimitPolicy(trimOrNull(request.rateLimitPolicy()));
            if (request.healthStatus() != null && !request.healthStatus().isBlank()) {
                source.setHealthStatus(request.healthStatus().trim().toUpperCase(Locale.ROOT));
            }
        }
        SourceEntity saved = sourceRepository.save(source);
        recordAudit(adminUserId, "UPDATE_SOURCE", "SOURCE", saved.getId().toString(), saved.getName());
        return AdminSourceDto.from(saved);
    }

    @Transactional
    public AdminSourceDto toggleSourceEnabled(UUID adminUserId, UUID sourceId, boolean enabled) {
        SourceEntity source = findSourceOrThrow(sourceId);
        source.setEnabled(enabled);
        SourceEntity saved = sourceRepository.save(source);
        recordAudit(adminUserId, "TOGGLE_SOURCE", "SOURCE", saved.getId().toString(), "enabled=" + enabled);
        return AdminSourceDto.from(saved);
    }

    @Transactional(readOnly = true)
    public SourceHealthDto getSourceHealth(UUID sourceId) {
        SourceEntity source = findSourceOrThrow(sourceId);
        long total = discoveryJobRepository.countBySourceId(sourceId);
        long failed = discoveryJobRepository.countBySourceIdAndStatus(sourceId, "FAILED");
        return new SourceHealthDto(
                source.getId(),
                source.getName(),
                source.isEnabled(),
                source.getHealthStatus(),
                source.getLastCheckedAt(),
                source.getLastSuccessAt(),
                total,
                failed
        );
    }

    // --- Discovery & Research Job Monitoring + Duplicate Review Queue ---

    @Transactional
    public DiscoveryJobDto runDiscoveryJob(UUID adminUserId, RunDiscoveryRequest request) {
        String key = (request != null && request.idempotencyKey() != null && !request.idempotencyKey().isBlank())
                ? request.idempotencyKey().trim()
                : "manual-" + UUID.randomUUID();
        DiscoveryJobEntity existing = discoveryJobRepository.findByIdempotencyKey(key).orElse(null);
        if (existing != null) {
            return DiscoveryJobDto.from(existing);
        }

        UUID sourceId = request != null ? request.sourceId() : null;
        SourceEntity source = null;
        if (sourceId != null) {
            source = findSourceOrThrow(sourceId);
        }
        String jobType = (request != null && request.jobType() != null && !request.jobType().isBlank())
                ? request.jobType().trim().toUpperCase(Locale.ROOT)
                : "FULL_SYNC";
        boolean fail = request != null && Boolean.TRUE.equals(request.simulateFailure());

        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        DiscoveryJobEntity job = new DiscoveryJobEntity(
                UUID.randomUUID(),
                sourceId,
                jobType,
                fail ? "FAILED" : "SUCCEEDED",
                key
        );
        job.setStartedAt(now);
        job.setCompletedAt(now);
        if (fail) {
            job.setErrorMessage("Simulated source fetch timeout");
            if (source != null) {
                source.setLastCheckedAt(now);
                source.setHealthStatus("DEGRADED");
                sourceRepository.save(source);
            }
        } else {
            int found = (int) opportunityRepository.count();
            job.setRecordsFound(found);
            job.setRecordsCreated(0);
            job.setRecordsUpdated(found);
            if (source != null) {
                source.setLastCheckedAt(now);
                source.setLastSuccessAt(now);
                source.setHealthStatus("HEALTHY");
                sourceRepository.save(source);
            }
        }
        DiscoveryJobEntity saved = discoveryJobRepository.save(job);
        recordAudit(adminUserId, "RUN_DISCOVERY_JOB", "DISCOVERY_JOB", saved.getId().toString(),
                "status=" + saved.getStatus());
        return DiscoveryJobDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DiscoveryJobDto> listDiscoveryJobs() {
        return discoveryJobRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(DiscoveryJobDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DiscoveryJobDto getDiscoveryJob(UUID jobId) {
        return DiscoveryJobDto.from(findDiscoveryJobOrThrow(jobId));
    }

    @Transactional
    public DiscoveryJobDto retryDiscoveryJob(UUID adminUserId, UUID jobId) {
        DiscoveryJobEntity job = findDiscoveryJobOrThrow(jobId);
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        job.setRetryCount(job.getRetryCount() + 1);
        job.setStatus("SUCCEEDED");
        job.setErrorMessage(null);
        job.setCompletedAt(now);
        int found = (int) opportunityRepository.count();
        job.setRecordsFound(found);
        job.setRecordsUpdated(found);
        if (job.getSourceId() != null) {
            sourceRepository.findById(job.getSourceId()).ifPresent(src -> {
                src.setLastCheckedAt(now);
                src.setLastSuccessAt(now);
                src.setHealthStatus("HEALTHY");
                sourceRepository.save(src);
            });
        }
        DiscoveryJobEntity saved = discoveryJobRepository.save(job);
        recordAudit(adminUserId, "RETRY_DISCOVERY_JOB", "DISCOVERY_JOB", saved.getId().toString(),
                "retryCount=" + saved.getRetryCount());
        return DiscoveryJobDto.from(saved);
    }

    @Transactional(readOnly = true)
    public DiscoveryStatsDto getDiscoveryStats() {
        List<DiscoveryJobEntity> jobs = discoveryJobRepository.findAll();
        long succeeded = jobs.stream().filter(j -> "SUCCEEDED".equals(j.getStatus())).count();
        long failed = jobs.stream().filter(j -> "FAILED".equals(j.getStatus())).count();
        long active = jobs.stream().filter(j -> "PENDING".equals(j.getStatus()) || "RUNNING".equals(j.getStatus())).count();
        long found = jobs.stream().mapToLong(DiscoveryJobEntity::getRecordsFound).sum();
        long created = jobs.stream().mapToLong(DiscoveryJobEntity::getRecordsCreated).sum();
        long updated = jobs.stream().mapToLong(DiscoveryJobEntity::getRecordsUpdated).sum();
        long enabledSources = sourceRepository.findByEnabledTrueOrderByNameAsc().size();
        return new DiscoveryStatsDto(
                jobs.size(),
                succeeded,
                failed,
                active,
                found,
                created,
                updated,
                duplicateReviewRepository.countByStatus("PENDING"),
                enabledSources
        );
    }

    @Transactional(readOnly = true)
    public List<DuplicateReviewItemDto> listReviewQueue(String status) {
        List<DuplicateReviewItemEntity> items = (status == null || status.isBlank())
                ? duplicateReviewRepository.findAllByOrderByCreatedAtDesc()
                : duplicateReviewRepository.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase(Locale.ROOT));
        return items.stream().map(DuplicateReviewItemDto::from).toList();
    }

    @Transactional
    public DuplicateReviewItemDto approveReviewItem(UUID adminUserId, UUID itemId) {
        DuplicateReviewItemEntity item = findReviewItemOrThrow(itemId);
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        item.setStatus("APPROVED");
        item.setReviewedBy(adminUserId);
        item.setReviewedAt(now);

        if (item.getMatchedOpportunityId() != null) {
            opportunityRepository.findById(item.getMatchedOpportunityId()).ifPresent(opp -> {
                opp.setLastVerifiedAt(now);
                opportunityRepository.save(opp);
            });
        } else {
            OpportunityEntity created = new OpportunityEntity(
                    UUID.randomUUID(),
                    OpportunityType.HACKATHON,
                    item.getCandidateTitle(),
                    normalizeTitle(item.getCandidateTitle()),
                    "Verified community/discovery submission from " + item.getCandidateUrl(),
                    "General",
                    item.getCandidateUrl(),
                    EventStatus.UPCOMING,
                    RegistrationStatus.OPEN,
                    ParticipationMode.ONLINE,
                    VerificationStatus.VERIFIED_SECONDARY
            );
            created.setLastVerifiedAt(now);
            OpportunityEntity savedOpp = opportunityRepository.save(created);
            item.setMatchedOpportunityId(savedOpp.getId());
        }

        DuplicateReviewItemEntity saved = duplicateReviewRepository.save(item);
        recordAudit(adminUserId, "APPROVE_DUPLICATE_REVIEW", "DUPLICATE_REVIEW", saved.getId().toString(),
                saved.getCandidateTitle());
        return DuplicateReviewItemDto.from(saved);
    }

    @Transactional
    public DuplicateReviewItemDto rejectReviewItem(UUID adminUserId, UUID itemId) {
        DuplicateReviewItemEntity item = findReviewItemOrThrow(itemId);
        item.setStatus("REJECTED");
        item.setReviewedBy(adminUserId);
        item.setReviewedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        DuplicateReviewItemEntity saved = duplicateReviewRepository.save(item);
        recordAudit(adminUserId, "REJECT_DUPLICATE_REVIEW", "DUPLICATE_REVIEW", saved.getId().toString(),
                saved.getCandidateTitle());
        return DuplicateReviewItemDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AdminResearchJobDto> listResearchJobs() {
        return researchJobRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(AdminResearchJobDto::from)
                .toList();
    }

    private SourceEntity findSourceOrThrow(UUID sourceId) {
        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Source not found"));
    }

    private DiscoveryJobEntity findDiscoveryJobOrThrow(UUID jobId) {
        return discoveryJobRepository.findById(jobId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Discovery job not found"));
    }

    private DuplicateReviewItemEntity findReviewItemOrThrow(UUID itemId) {
        return duplicateReviewRepository.findById(itemId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Review queue item not found"));
    }

    private void recordAudit(UUID adminUserId, String action, String targetType, String targetId, String details) {
        auditLogRepository.save(new AdminAuditLogEntity(
                UUID.randomUUID(),
                adminUserId,
                action,
                targetType,
                targetId,
                details
        ));
    }

    private static <T> PageResponseDto<T> paginate(List<T> all, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int total = all.size();
        int from = Math.min(safePage * safeSize, total);
        int to = Math.min(from + safeSize, total);
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new PageResponseDto<>(
                all.subList(from, to),
                safePage,
                safeSize,
                total,
                totalPages,
                to < total
        );
    }

    private static String normalizeTitle(String title) {
        return title.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static String upperOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
