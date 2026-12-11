package com.hackorbit.roadmaps;

import com.hackorbit.ai.AiPayloads.GeneratedRoadmapPayload;
import com.hackorbit.ai.AiPayloads.GeneratedStagePayload;
import com.hackorbit.ai.AiPayloads.GeneratedTaskPayload;
import com.hackorbit.ai.AiPayloads.RoadmapInputsDto;
import com.hackorbit.ai.AiProviderPort;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.problems.ProblemStatementEntity;
import com.hackorbit.problems.ProblemStatementRepository;
import com.hackorbit.research.ResearchJobEntity;
import com.hackorbit.research.ResearchJobRepository;
import com.hackorbit.roadmaps.RoadmapValidator.ValidationSummary;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class RoadmapService {

    private final AiProviderPort aiProvider;
    private final RoadmapValidator validator;
    private final Executor researchTaskExecutor;
    private final RoadmapRepository roadmapRepository;
    private final RoadmapStageRepository stageRepository;
    private final RoadmapTaskRepository taskRepository;
    private final ProblemStatementRepository problemRepository;
    private final OpportunityRepository opportunityRepository;
    private final ResearchJobRepository jobRepository;
    private final JsonSupport jsonSupport;
    private final ObjectMapper objectMapper;

    public RoadmapService(
            AiProviderPort aiProvider,
            RoadmapValidator validator,
            @Qualifier("researchTaskExecutor") Executor researchTaskExecutor,
            RoadmapRepository roadmapRepository,
            RoadmapStageRepository stageRepository,
            RoadmapTaskRepository taskRepository,
            ProblemStatementRepository problemRepository,
            OpportunityRepository opportunityRepository,
            ResearchJobRepository jobRepository,
            JsonSupport jsonSupport,
            ObjectMapper objectMapper
    ) {
        this.aiProvider = aiProvider;
        this.validator = validator;
        this.researchTaskExecutor = researchTaskExecutor;
        this.roadmapRepository = roadmapRepository;
        this.stageRepository = stageRepository;
        this.taskRepository = taskRepository;
        this.problemRepository = problemRepository;
        this.opportunityRepository = opportunityRepository;
        this.jobRepository = jobRepository;
        this.jsonSupport = jsonSupport;
        this.objectMapper = objectMapper;
    }

    public QueuedRoadmapDto queueGenerate(UUID userId, UUID problemId, GenerateRoadmapRequest req) {
        ProblemStatementEntity problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Problem statement not found"));

        RoadmapInputsDto inputs = toInputs(req);
        RoadmapEntity roadmap = roadmapRepository.save(new RoadmapEntity(
                UUID.randomUUID(),
                userId,
                problemId,
                "A–Z Roadmap: " + problem.getTitle(),
                "GENERATING",
                jsonSupport.writeJson(inputs)
        ));
        ResearchJobEntity job = jobRepository.save(new ResearchJobEntity(
                UUID.randomUUID(),
                problem.getOpportunityId(),
                null,
                userId,
                "ROADMAP_GENERATION",
                "QUEUED"
        ));
        researchTaskExecutor.execute(() -> executeGenerate(job.getId(), roadmap.getId(), problemId, inputs, false));
        return new QueuedRoadmapDto(roadmap.getId(), "QUEUED", job.getId());
    }

    public QueuedRoadmapDto queueRegenerate(UUID userId, UUID roadmapId, GenerateRoadmapRequest req) {
        RoadmapEntity roadmap = findOwned(userId, roadmapId, false);
        ProblemStatementEntity problem = problemRepository.findById(roadmap.getProblemStatementId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Problem statement not found"));

        RoadmapInputsDto inputs = req != null ? toInputs(req) : parseInputs(roadmap.getInputsJson());
        roadmap.setInputsJson(jsonSupport.writeJson(inputs));
        roadmap.setStatus("GENERATING");
        roadmapRepository.save(roadmap);

        ResearchJobEntity job = jobRepository.save(new ResearchJobEntity(
                UUID.randomUUID(),
                problem.getOpportunityId(),
                null,
                userId,
                "ROADMAP_REGENERATION",
                "QUEUED"
        ));
        researchTaskExecutor.execute(() -> executeGenerate(job.getId(), roadmap.getId(), problem.getId(), inputs, true));
        return new QueuedRoadmapDto(roadmap.getId(), "QUEUED", job.getId());
    }

    @Transactional(readOnly = true)
    public RoadmapDetailDto getRoadmap(UUID userId, boolean isAdmin, UUID roadmapId) {
        RoadmapEntity roadmap = findOwned(userId, roadmapId, isAdmin);
        List<RoadmapStageEntity> stages = stageRepository.findByRoadmapIdOrderByStageOrderAsc(roadmapId);
        List<UUID> stageIds = stages.stream().map(RoadmapStageEntity::getId).toList();
        List<RoadmapTaskEntity> allTasks = stageIds.isEmpty() ? List.of() : taskRepository.findByStageIdInOrderByTaskOrderAsc(stageIds);

        List<StageDto> stageDtos = stages.stream()
                .map(s -> {
                    List<TaskDto> tasks = allTasks.stream()
                            .filter(t -> t.getStageId().equals(s.getId()))
                            .map(t -> new TaskDto(
                                    t.getId(), t.getTitle(), t.getDescription(), t.getTaskOrder(),
                                    t.getStatus(), t.getEstimatedMinutes(), t.getTechnicalNotes(),
                                    jsonSupport.readStringList(t.getEndpointRefsJson())
                            ))
                            .toList();
                    return new StageDto(
                            s.getId(),
                            s.getStageCode(),
                            s.getStageTitle(),
                            s.getStageOrder(),
                            s.isApplicable() ? "READY" : "NOT_APPLICABLE",
                            s.getNotApplicableReason(),
                            s.getObjective(),
                            jsonSupport.readStringList(s.getPrerequisitesJson()),
                            jsonSupport.readStringList(s.getInstructionsJson()),
                            jsonSupport.readStringList(s.getDeliverablesJson()),
                            jsonSupport.readStringList(s.getAcceptanceCriteriaJson()),
                            s.getEstimatedMinutes(),
                            jsonSupport.readStringList(s.getDependencyCodesJson()),
                            jsonSupport.readStringList(s.getEndpointRefsJson()),
                            jsonSupport.readStringList(s.getRisksJson()),
                            jsonSupport.readStringList(s.getSourcesJson()),
                            tasks
                    );
                })
                .toList();

        return new RoadmapDetailDto(
                roadmap.getId(),
                roadmap.getUserId(),
                roadmap.getProblemStatementId(),
                roadmap.getTitle(),
                roadmap.getStatus(),
                parseInputs(roadmap.getInputsJson()),
                stageDtos,
                roadmap.getGeneratedAt(),
                roadmap.getUpdatedAt()
        );
    }

    @Transactional
    public RoadmapSummaryDto updateRoadmap(UUID userId, UUID roadmapId, UpdateRoadmapRequest request) {
        RoadmapEntity roadmap = findOwned(userId, roadmapId, false);
        if (request.title() != null && !request.title().isBlank()) {
            roadmap.setTitle(request.title().trim());
        }
        if (request.status() != null && ("ARCHIVED".equals(request.status()) || "READY".equals(request.status()))) {
            roadmap.setStatus(request.status());
        }
        return toSummary(roadmapRepository.save(roadmap));
    }

    @Transactional(readOnly = true)
    public List<RoadmapSummaryDto> listMyRoadmaps(UUID userId) {
        return roadmapRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional
    protected void executeGenerate(
            UUID jobId,
            UUID roadmapId,
            UUID problemId,
            RoadmapInputsDto inputs,
            boolean preserveTitle
    ) {
        ResearchJobEntity job = jobRepository.findById(jobId).orElse(null);
        RoadmapEntity roadmap = roadmapRepository.findById(roadmapId).orElse(null);
        if (job == null || roadmap == null) {
            return;
        }
        Instant start = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        job.setStatus("RUNNING");
        job.setStartedAt(start);
        jobRepository.save(job);

        try {
            ProblemStatementEntity problem = problemRepository.findById(problemId).orElseThrow();
            OpportunityEntity opp = opportunityRepository.findById(problem.getOpportunityId()).orElseThrow();

            GeneratedRoadmapPayload payload = aiProvider.generateRoadmap(problem, opp, inputs);
            ValidationSummary validation = validator.validate(payload, inputs);

            stageRepository.deleteByRoadmapId(roadmapId);
            stageRepository.flush();

            for (GeneratedStagePayload st : payload.stages()) {
                RoadmapStageEntity savedStage = stageRepository.save(new RoadmapStageEntity(
                        UUID.randomUUID(),
                        roadmapId,
                        st.code(),
                        st.title(),
                        st.order(),
                        st.applicable(),
                        st.notApplicableReason(),
                        st.objective(),
                        jsonSupport.writeJson(st.prerequisites()),
                        jsonSupport.writeJson(st.instructions()),
                        jsonSupport.writeJson(st.deliverables()),
                        jsonSupport.writeJson(st.acceptanceCriteria()),
                        st.estimatedMinutes(),
                        jsonSupport.writeJson(st.dependencyCodes()),
                        jsonSupport.writeJson(st.endpointRefs()),
                        jsonSupport.writeJson(st.risks()),
                        jsonSupport.writeJson(st.sources())
                ));
                if (st.tasks() != null) {
                    for (GeneratedTaskPayload task : st.tasks()) {
                        taskRepository.save(new RoadmapTaskEntity(
                                UUID.randomUUID(),
                                savedStage.getId(),
                                task.title(),
                                task.description(),
                                task.taskOrder(),
                                "TODO",
                                task.estimatedMinutes(),
                                "[]",
                                task.technicalNotes(),
                                jsonSupport.writeJson(task.endpointRefs())
                        ));
                    }
                }
            }

            if (!preserveTitle && payload.title() != null && !payload.title().isBlank()) {
                roadmap.setTitle(payload.title());
            }
            roadmap.setRoadmapJson(jsonSupport.writeJson(validation));
            roadmap.setStatus("READY");
            roadmap.setGeneratedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            roadmapRepository.save(roadmap);

            job.setStatus("COMPLETED");
            job.setCompletedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            jobRepository.save(job);
        } catch (Exception ex) {
            roadmap.setStatus("FAILED");
            roadmapRepository.save(roadmap);
            job.setStatus("FAILED");
            job.setErrorMessage(ex.getMessage());
            job.setCompletedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            jobRepository.save(job);
        }
    }

    public RoadmapEntity findOwned(UUID userId, UUID roadmapId, boolean isAdmin) {
        RoadmapEntity roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Roadmap not found"));
        if (!isAdmin && !roadmap.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to access this roadmap");
        }
        return roadmap;
    }

    private RoadmapSummaryDto toSummary(RoadmapEntity r) {
        return new RoadmapSummaryDto(r.getId(), r.getProblemStatementId(), r.getTitle(), r.getStatus(), r.getGeneratedAt(), r.getUpdatedAt());
    }

    private RoadmapInputsDto toInputs(GenerateRoadmapRequest req) {
        if (req == null) {
            return new RoadmapInputsDto(2, 24, "INTERMEDIATE", List.of("Java", "Spring Boot", "React", "PostgreSQL"), List.of(), true);
        }
        return new RoadmapInputsDto(
                req.teamSize() != null && req.teamSize() > 0 ? req.teamSize() : 2,
                req.availableHours() != null && req.availableHours() > 0 ? req.availableHours() : 24,
                req.skillLevel() != null && !req.skillLevel().isBlank() ? req.skillLevel().trim() : "INTERMEDIATE",
                req.preferredStack() != null ? req.preferredStack() : List.of("Java", "Spring Boot", "React", "PostgreSQL"),
                req.constraints() != null ? req.constraints() : List.of(),
                req.includeCodeGuidance() == null || req.includeCodeGuidance()
        );
    }

    private RoadmapInputsDto parseInputs(String json) {
        try {
            return objectMapper.readValue(json, RoadmapInputsDto.class);
        } catch (Exception ex) {
            return new RoadmapInputsDto(2, 24, "INTERMEDIATE", List.of(), List.of(), true);
        }
    }

    public record GenerateRoadmapRequest(
            Integer teamSize, Integer availableHours, String skillLevel,
            List<String> preferredStack, List<String> constraints, Boolean includeCodeGuidance
    ) {}

    public record UpdateRoadmapRequest(String title, String status) {}

    public record QueuedRoadmapDto(UUID roadmapId, String status, UUID jobId) {}

    public record RoadmapSummaryDto(
            UUID id, UUID problemStatementId, String title, String status, Instant generatedAt, Instant updatedAt
    ) {}

    public record TaskDto(
            UUID id, String title, String description, int taskOrder,
            String status, int estimatedMinutes, String technicalNotes, List<String> endpointRefs
    ) {}

    public record StageDto(
            UUID id, String code, String title, int order, String applicability, String notApplicableReason,
            String objective, List<String> prerequisites, List<String> instructions, List<String> deliverables,
            List<String> acceptanceCriteria, int estimatedMinutes, List<String> dependencies,
            List<String> endpointRefs, List<String> risks, List<String> sources, List<TaskDto> tasks
    ) {}

    public record RoadmapDetailDto(
            UUID id, UUID userId, UUID problemStatementId, String title, String status,
            RoadmapInputsDto inputs, List<StageDto> stages, Instant generatedAt, Instant updatedAt
    ) {}
}
