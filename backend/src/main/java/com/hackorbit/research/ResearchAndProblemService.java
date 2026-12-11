package com.hackorbit.research;

import com.hackorbit.ai.AiPayloads.ClaimInput;
import com.hackorbit.ai.AiPayloads.DiscoveredPaperPayload;
import com.hackorbit.ai.AiPayloads.EventResearchPayload;
import com.hackorbit.ai.AiPayloads.ProblemAnalysisPayload;
import com.hackorbit.ai.AiPayloads.SourceInput;
import com.hackorbit.ai.AiProviderPort;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.opportunities.model.EventSourceEntity;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.repository.EventSourceRepository;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.opportunities.service.OpportunityQueryService;
import com.hackorbit.papers.ResearchPaperEntity;
import com.hackorbit.papers.ResearchPaperRepository;
import com.hackorbit.problems.ProblemAnalysisEntity;
import com.hackorbit.problems.ProblemAnalysisRepository;
import com.hackorbit.problems.ProblemStatementEntity;
import com.hackorbit.problems.ProblemStatementRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class ResearchAndProblemService {

    private final AiProviderPort aiProvider;
    private final Executor researchTaskExecutor;
    private final OpportunityRepository opportunityRepository;
    private final OpportunityQueryService opportunityQueryService;
    private final EventSourceRepository eventSourceRepository;
    private final ProblemStatementRepository problemRepository;
    private final ProblemAnalysisRepository problemAnalysisRepository;
    private final ResearchReportRepository reportRepository;
    private final ResearchSourceRepository sourceRepository;
    private final ResearchClaimRepository claimRepository;
    private final ClaimSourceRepository claimSourceRepository;
    private final ResearchJobRepository jobRepository;
    private final ResearchPaperRepository paperRepository;
    private final JsonSupport jsonSupport;
    private final ObjectMapper objectMapper;

    public ResearchAndProblemService(
            AiProviderPort aiProvider,
            @Qualifier("researchTaskExecutor") Executor researchTaskExecutor,
            OpportunityRepository opportunityRepository,
            OpportunityQueryService opportunityQueryService,
            EventSourceRepository eventSourceRepository,
            ProblemStatementRepository problemRepository,
            ProblemAnalysisRepository problemAnalysisRepository,
            ResearchReportRepository reportRepository,
            ResearchSourceRepository sourceRepository,
            ResearchClaimRepository claimRepository,
            ClaimSourceRepository claimSourceRepository,
            ResearchJobRepository jobRepository,
            ResearchPaperRepository paperRepository,
            JsonSupport jsonSupport,
            ObjectMapper objectMapper
    ) {
        this.aiProvider = aiProvider;
        this.researchTaskExecutor = researchTaskExecutor;
        this.opportunityRepository = opportunityRepository;
        this.opportunityQueryService = opportunityQueryService;
        this.eventSourceRepository = eventSourceRepository;
        this.problemRepository = problemRepository;
        this.problemAnalysisRepository = problemAnalysisRepository;
        this.reportRepository = reportRepository;
        this.sourceRepository = sourceRepository;
        this.claimRepository = claimRepository;
        this.claimSourceRepository = claimSourceRepository;
        this.jobRepository = jobRepository;
        this.paperRepository = paperRepository;
        this.jsonSupport = jsonSupport;
        this.objectMapper = objectMapper;
    }

    public QueuedJobDto queueOpportunityResearch(UUID userId, UUID opportunityId) {
        if (!opportunityRepository.existsById(opportunityId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found");
        }
        ResearchReportEntity report = reportRepository.save(new ResearchReportEntity(
                UUID.randomUUID(), opportunityId, null, "FULL_EVENT", "QUEUED", aiProvider.providerKey()));
        ResearchJobEntity job = jobRepository.save(new ResearchJobEntity(
                UUID.randomUUID(), opportunityId, report.getId(), userId, "EVENT_RESEARCH", "QUEUED"));

        researchTaskExecutor.execute(() -> executeOpportunityResearch(job.getId(), report.getId(), opportunityId));
        return new QueuedJobDto(job.getId(), report.getId(), "QUEUED", job.getJobType());
    }

    public QueuedJobDto retryReport(UUID userId, UUID reportId) {
        ResearchReportEntity report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Research report not found"));
        report.setStatus("QUEUED");
        report.setErrorSummary(null);
        reportRepository.save(report);

        ResearchJobEntity job = jobRepository.save(new ResearchJobEntity(
                UUID.randomUUID(), report.getOpportunityId(), report.getId(), userId, "EVENT_RESEARCH_RETRY", "QUEUED"));
        researchTaskExecutor.execute(() -> executeOpportunityResearch(job.getId(), report.getId(), report.getOpportunityId()));
        return new QueuedJobDto(job.getId(), report.getId(), "QUEUED", job.getJobType());
    }

    @Transactional(readOnly = true)
    public List<ResearchReportDto> listReportsForOpportunity(UUID opportunityId) {
        if (!opportunityRepository.existsById(opportunityId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found");
        }
        return reportRepository.findByOpportunityIdOrderByCreatedAtDesc(opportunityId).stream()
                .map(this::toReportDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResearchReportDto getReport(UUID reportId) {
        ResearchReportEntity report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Research report not found"));
        return toReportDto(report);
    }

    @Transactional(readOnly = true)
    public CombinedIntelligenceDto getCombinedIntelligence(UUID opportunityId) {
        var detail = opportunityQueryService.getDetail(opportunityId, null);
        var orgs = opportunityQueryService.getOrganizations(opportunityId);
        var people = opportunityQueryService.getPeople(opportunityId);
        var problems = opportunityQueryService.getProblems(opportunityId);
        var sources = opportunityQueryService.getSources(opportunityId);
        ResearchReportDto latestReport = reportRepository.findByOpportunityIdOrderByCreatedAtDesc(opportunityId).stream()
                .findFirst()
                .map(this::toReportDto)
                .orElse(null);
        return new CombinedIntelligenceDto(detail, orgs, people, problems, sources, latestReport);
    }

    @Transactional(readOnly = true)
    public ResearchJobDto getJob(UUID userId, boolean isAdmin, UUID jobId) {
        ResearchJobEntity job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Research job not found"));
        if (!isAdmin && job.getRequestedByUserId() != null && !job.getRequestedByUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to view this job");
        }
        return new ResearchJobDto(
                job.getId(), job.getOpportunityId(), job.getReportId(), job.getJobType(),
                job.getStatus(), job.getStartedAt(), job.getCompletedAt(), job.getErrorMessage()
        );
    }

    public QueuedJobDto queueProblemAnalysis(UUID userId, UUID problemId) {
        ProblemStatementEntity problem = findProblemOrThrow(problemId);
        ResearchJobEntity job = jobRepository.save(new ResearchJobEntity(
                UUID.randomUUID(), problem.getOpportunityId(), null, userId, "PROBLEM_ANALYSIS", "QUEUED"));
        researchTaskExecutor.execute(() -> executeProblemAnalysis(job.getId(), problemId));
        return new QueuedJobDto(job.getId(), null, "QUEUED", job.getJobType());
    }

    @Transactional(readOnly = true)
    public ProblemAnalysisViewDto getProblemAnalysis(UUID problemId) {
        ProblemStatementEntity problem = findProblemOrThrow(problemId);
        ProblemAnalysisEntity analysis = problemAnalysisRepository.findByProblemStatementId(problemId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Problem analysis not generated yet"));
        ProblemAnalysisPayload payload;
        try {
            payload = objectMapper.readValue(analysis.getAnalysisJson(), ProblemAnalysisPayload.class);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR, "Malformed stored analysis");
        }
        return new ProblemAnalysisViewDto(
                analysis.getId(),
                problem.getId(),
                problem.getTitle(),
                problem.getOfficialDescription(),
                analysis.getStatus(),
                analysis.getModelProvider(),
                payload,
                analysis.getUpdatedAt()
        );
    }

    public QueuedJobDto queuePaperDiscovery(UUID userId, UUID problemId) {
        ProblemStatementEntity problem = findProblemOrThrow(problemId);
        ResearchJobEntity job = jobRepository.save(new ResearchJobEntity(
                UUID.randomUUID(), problem.getOpportunityId(), null, userId, "PAPER_DISCOVERY", "QUEUED"));
        researchTaskExecutor.execute(() -> executePaperDiscovery(job.getId(), problemId));
        return new QueuedJobDto(job.getId(), null, "QUEUED", job.getJobType());
    }

    @Transactional(readOnly = true)
    public List<PaperDto> getPapers(UUID problemId) {
        findProblemOrThrow(problemId);
        return paperRepository.findByProblemStatementIdOrderByCreatedAtAsc(problemId).stream()
                .map(p -> new PaperDto(
                        p.getId(), p.getProblemStatementId(), p.getTitle(),
                        jsonSupport.readStringList(p.getAuthorsJson()), p.getAbstractText(),
                        p.getPublicationDate(), p.getDoi(), p.getPaperUrl(), p.getPublisher(),
                        p.getRelevanceExplanation(), p.isPeerReviewed()
                ))
                .toList();
    }

    @Transactional
    protected void executeOpportunityResearch(UUID jobId, UUID reportId, UUID opportunityId) {
        ResearchJobEntity job = jobRepository.findById(jobId).orElse(null);
        ResearchReportEntity report = reportRepository.findById(reportId).orElse(null);
        if (job == null || report == null) {
            return;
        }
        Instant started = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        job.setStatus("RUNNING");
        job.setStartedAt(started);
        report.setStatus("RUNNING");
        report.setStartedAt(started);
        jobRepository.save(job);
        reportRepository.save(report);

        try {
            OpportunityEntity opp = opportunityRepository.findById(opportunityId).orElseThrow();
            List<ProblemStatementEntity> problems = problemRepository.findByOpportunityIdOrderByCreatedAtAsc(opportunityId);
            List<EventSourceEntity> eventSources = eventSourceRepository.findByOpportunityIdOrderByOfficialSourceDescLastSeenAtDesc(opportunityId);

            EventResearchPayload payload = aiProvider.researchOpportunity(opp, problems, eventSources);

            claimRepository.deleteByReportId(reportId);
            sourceRepository.deleteByReportId(reportId);

            List<ResearchSourceEntity> savedSources = new ArrayList<>();
            for (SourceInput src : payload.sources()) {
                savedSources.add(sourceRepository.save(new ResearchSourceEntity(
                        UUID.randomUUID(),
                        reportId,
                        src.url(),
                        src.url(),
                        src.title(),
                        src.publisher(),
                        src.sourceType(),
                        src.accessedAt() != null ? src.accessedAt() : Instant.now().truncatedTo(ChronoUnit.SECONDS),
                        src.authorityLevel()
                )));
            }

            for (ClaimInput claim : payload.claims()) {
                ResearchClaimEntity savedClaim = claimRepository.save(new ResearchClaimEntity(
                        UUID.randomUUID(),
                        reportId,
                        claim.claimText(),
                        claim.claimType(),
                        claim.informationClass(),
                        claim.confidence(),
                        claim.verificationStatus()
                ));
                if (claim.sourceIndices() != null) {
                    for (Integer idx : claim.sourceIndices()) {
                        if (idx != null && idx >= 0 && idx < savedSources.size()) {
                            claimSourceRepository.save(new ClaimSourceEntity(
                                    UUID.randomUUID(), savedClaim.getId(), savedSources.get(idx).getId(), "SUPPORTS"));
                        }
                    }
                }
            }

            Instant completed = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            report.setReportJson(jsonSupport.writeJson(payload.sections()));
            report.setModelProvider(aiProvider.providerKey());
            report.setStatus("COMPLETED");
            report.setCompletedAt(completed);
            reportRepository.save(report);

            job.setStatus("COMPLETED");
            job.setCompletedAt(completed);
            jobRepository.save(job);
        } catch (Exception ex) {
            Instant failedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            report.setStatus("FAILED");
            report.setErrorSummary(ex.getMessage());
            report.setCompletedAt(failedAt);
            reportRepository.save(report);

            job.setStatus("FAILED");
            job.setErrorMessage(ex.getMessage());
            job.setCompletedAt(failedAt);
            jobRepository.save(job);
        }
    }

    @Transactional
    protected void executeProblemAnalysis(UUID jobId, UUID problemId) {
        ResearchJobEntity job = jobRepository.findById(jobId).orElse(null);
        if (job == null) {
            return;
        }
        job.setStatus("RUNNING");
        job.setStartedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        jobRepository.save(job);
        try {
            ProblemStatementEntity problem = findProblemOrThrow(problemId);
            OpportunityEntity opp = opportunityRepository.findById(problem.getOpportunityId()).orElseThrow();
            ProblemAnalysisPayload payload = aiProvider.analyzeProblem(problem, opp);
            String json = jsonSupport.writeJson(payload);

            ProblemAnalysisEntity entity = problemAnalysisRepository.findByProblemStatementId(problemId)
                    .orElseGet(() -> new ProblemAnalysisEntity(UUID.randomUUID(), problemId, json, aiProvider.providerKey(), "COMPLETED"));
            entity.setAnalysisJson(json);
            entity.setModelProvider(aiProvider.providerKey());
            entity.setStatus("COMPLETED");
            problemAnalysisRepository.save(entity);

            job.setStatus("COMPLETED");
            job.setCompletedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            jobRepository.save(job);
        } catch (Exception ex) {
            job.setStatus("FAILED");
            job.setErrorMessage(ex.getMessage());
            job.setCompletedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            jobRepository.save(job);
        }
    }

    @Transactional
    protected void executePaperDiscovery(UUID jobId, UUID problemId) {
        ResearchJobEntity job = jobRepository.findById(jobId).orElse(null);
        if (job == null) {
            return;
        }
        job.setStatus("RUNNING");
        job.setStartedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        jobRepository.save(job);
        try {
            ProblemStatementEntity problem = findProblemOrThrow(problemId);
            List<DiscoveredPaperPayload> papers = aiProvider.discoverPapers(problem);
            paperRepository.deleteByProblemStatementId(problemId);
            for (DiscoveredPaperPayload p : papers) {
                paperRepository.save(new ResearchPaperEntity(
                        UUID.randomUUID(),
                        problemId,
                        p.title(),
                        jsonSupport.writeJson(p.authors()),
                        p.abstractText(),
                        p.publicationDate(),
                        p.doi(),
                        p.paperUrl(),
                        p.publisher(),
                        p.relevanceExplanation(),
                        p.peerReviewed()
                ));
            }
            job.setStatus("COMPLETED");
            job.setCompletedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            jobRepository.save(job);
        } catch (Exception ex) {
            job.setStatus("FAILED");
            job.setErrorMessage(ex.getMessage());
            job.setCompletedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            jobRepository.save(job);
        }
    }

    private ProblemStatementEntity findProblemOrThrow(UUID problemId) {
        return problemRepository.findById(problemId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Problem statement not found"));
    }

    private ResearchReportDto toReportDto(ResearchReportEntity report) {
        List<ResearchSourceEntity> sources = sourceRepository.findByReportId(report.getId());
        List<ResearchClaimEntity> claims = claimRepository.findByReportId(report.getId());
        List<UUID> claimIds = claims.stream().map(ResearchClaimEntity::getId).toList();
        Map<UUID, List<UUID>> claimToSourceIds = claimIds.isEmpty()
                ? Map.of()
                : claimSourceRepository.findByClaimIdIn(claimIds).stream()
                        .collect(Collectors.groupingBy(
                                ClaimSourceEntity::getClaimId,
                                Collectors.mapping(ClaimSourceEntity::getResearchSourceId, Collectors.toList())
                        ));

        List<ResearchClaimDto> claimDtos = claims.stream()
                .map(c -> new ResearchClaimDto(
                        c.getId(), c.getClaimText(), c.getClaimType(), c.getInformationClass(),
                        c.getConfidence(), c.getVerificationStatus(),
                        claimToSourceIds.getOrDefault(c.getId(), List.of())
                ))
                .toList();

        List<ResearchSourceDto> sourceDtos = sources.stream()
                .map(s -> new ResearchSourceDto(
                        s.getId(), s.getTitle(), s.getUrl(), s.getPublisher(),
                        s.getSourceType(), s.getAccessedAt(), s.getAuthorityLevel()
                ))
                .toList();

        return new ResearchReportDto(
                report.getId(),
                report.getOpportunityId(),
                report.getStatus(),
                report.getModelProvider(),
                jsonSupport.readMap(report.getReportJson()),
                claimDtos,
                sourceDtos,
                report.getStartedAt(),
                report.getCompletedAt(),
                report.getErrorSummary()
        );
    }

    public record QueuedJobDto(UUID jobId, UUID reportId, String status, String jobType) {}

    public record ResearchSourceDto(
            UUID id, String title, String url, String publisher,
            String sourceType, Instant accessedAt, String authorityLevel
    ) {}

    public record ResearchClaimDto(
            UUID id, String claim, String claimType, String informationClass,
            double confidence, String verificationStatus, List<UUID> sourceIds
    ) {}

    public record ResearchReportDto(
            UUID id, UUID hackathonId, String status, String modelProvider,
            Map<String, Object> sections, List<ResearchClaimDto> claims, List<ResearchSourceDto> sources,
            Instant startedAt, Instant completedAt, String errorSummary
    ) {}

    public record CombinedIntelligenceDto(
            Object opportunity, Object organizations, Object people, Object problems, Object sources, ResearchReportDto latestReport
    ) {}

    public record ResearchJobDto(
            UUID id, UUID hackathonId, UUID reportId, String jobType,
            String status, Instant startedAt, Instant completedAt, String errorMessage
    ) {}

    public record ProblemAnalysisViewDto(
            UUID id, UUID problemStatementId, String title, String officialDescription,
            String status, String modelProvider, ProblemAnalysisPayload analysis, Instant updatedAt
    ) {}

    public record PaperDto(
            UUID id, UUID problemStatementId, String title, List<String> authors,
            String abstractText, String publicationDate, String doi, String paperUrl,
            String publisher, String relevanceExplanation, boolean peerReviewed
    ) {}
}
