package com.hackorbit.projectlab;

import com.hackorbit.ai.AiPayloads.MentorChatResponseDto;
import com.hackorbit.ai.AiPayloads.ProjectLabContext;
import com.hackorbit.ai.AiProviderPort;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.problems.ProblemStatementEntity;
import com.hackorbit.problems.ProblemStatementRepository;
import com.hackorbit.roadmaps.RoadmapEntity;
import com.hackorbit.roadmaps.RoadmapService;
import com.hackorbit.roadmaps.RoadmapService.RoadmapDetailDto;
import com.hackorbit.roadmaps.RoadmapService.RoadmapSummaryDto;
import com.hackorbit.roadmaps.RoadmapStageEntity;
import com.hackorbit.roadmaps.RoadmapStageRepository;
import com.hackorbit.roadmaps.RoadmapTaskEntity;
import com.hackorbit.roadmaps.RoadmapTaskRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectLabService {

    private static final Set<String> VALID_TASK_STATUSES = Set.of("TODO", "IN_PROGRESS", "BLOCKED", "DONE", "SKIPPED");

    private final ProjectLabSessionRepository sessionRepository;
    private final ProjectLabTaskUpdateRepository taskUpdateRepository;
    private final ProjectLabMessageRepository messageRepository;
    private final RoadmapService roadmapService;
    private final RoadmapStageRepository stageRepository;
    private final RoadmapTaskRepository taskRepository;
    private final ProblemStatementRepository problemRepository;
    private final AiProviderPort aiProvider;
    private final JsonSupport jsonSupport;

    public ProjectLabService(
            ProjectLabSessionRepository sessionRepository,
            ProjectLabTaskUpdateRepository taskUpdateRepository,
            ProjectLabMessageRepository messageRepository,
            RoadmapService roadmapService,
            RoadmapStageRepository stageRepository,
            RoadmapTaskRepository taskRepository,
            ProblemStatementRepository problemRepository,
            AiProviderPort aiProvider,
            JsonSupport jsonSupport
    ) {
        this.sessionRepository = sessionRepository;
        this.taskUpdateRepository = taskUpdateRepository;
        this.messageRepository = messageRepository;
        this.roadmapService = roadmapService;
        this.stageRepository = stageRepository;
        this.taskRepository = taskRepository;
        this.problemRepository = problemRepository;
        this.aiProvider = aiProvider;
        this.jsonSupport = jsonSupport;
    }

    @Transactional(readOnly = true)
    public ProjectLabOverviewDto listProjects(UUID userId) {
        List<SessionSummaryDto> sessions = sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(s -> toSessionSummary(s))
                .toList();
        List<RoadmapSummaryDto> roadmaps = roadmapService.listMyRoadmaps(userId);
        return new ProjectLabOverviewDto(sessions, roadmaps);
    }

    @Transactional
    public SessionSummaryDto createSession(UUID userId, CreateSessionRequest request) {
        RoadmapEntity roadmap = roadmapService.findOwned(userId, request.roadmapId(), false);
        String title = (request.title() == null || request.title().isBlank()) ? roadmap.getTitle() : request.title().trim();
        ProjectLabSessionEntity saved = sessionRepository.save(new ProjectLabSessionEntity(
                UUID.randomUUID(),
                userId,
                roadmap.getId(),
                title,
                "ACTIVE",
                request.targetDeadline()
        ));
        return toSessionSummary(saved);
    }

    @Transactional(readOnly = true)
    public SessionDetailDto getSession(UUID userId, UUID sessionId) {
        ProjectLabSessionEntity session = findOwnedSession(userId, sessionId);
        List<LabTaskDto> tasks = getSessionTasks(userId, sessionId);
        return new SessionDetailDto(toSessionSummary(session), computeProgress(tasks), tasks);
    }

    @Transactional(readOnly = true)
    public List<LabTaskDto> getSessionTasks(UUID userId, UUID sessionId) {
        ProjectLabSessionEntity session = findOwnedSession(userId, sessionId);
        List<RoadmapStageEntity> stages = stageRepository.findByRoadmapIdOrderByStageOrderAsc(session.getRoadmapId());
        Map<UUID, RoadmapStageEntity> stageById = stages.stream()
                .collect(Collectors.toMap(RoadmapStageEntity::getId, s -> s));
        List<UUID> stageIds = stages.stream().map(RoadmapStageEntity::getId).toList();
        if (stageIds.isEmpty()) {
            return List.of();
        }
        Map<UUID, ProjectLabTaskUpdateEntity> updatesByTaskId = taskUpdateRepository.findBySessionId(sessionId).stream()
                .collect(Collectors.toMap(ProjectLabTaskUpdateEntity::getRoadmapTaskId, u -> u));

        return taskRepository.findByStageIdInOrderByTaskOrderAsc(stageIds).stream()
                .map(t -> {
                    RoadmapStageEntity st = stageById.get(t.getStageId());
                    ProjectLabTaskUpdateEntity upd = updatesByTaskId.get(t.getId());
                    return new LabTaskDto(
                            t.getId(),
                            st != null ? st.getStageCode() : "?",
                            st != null ? st.getStageTitle() : "",
                            t.getTitle(),
                            t.getDescription(),
                            upd != null ? upd.getStatus() : t.getStatus(),
                            upd != null ? upd.getNotes() : null,
                            t.getEstimatedMinutes(),
                            jsonSupport.readStringList(t.getEndpointRefsJson())
                    );
                })
                .toList();
    }

    @Transactional
    public LabTaskDto updateTask(UUID userId, UUID sessionId, UUID taskId, UpdateLabTaskRequest request) {
        ProjectLabSessionEntity session = findOwnedSession(userId, sessionId);
        RoadmapTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Task not found"));
        RoadmapStageEntity stage = stageRepository.findById(task.getStageId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Stage not found"));
        if (!stage.getRoadmapId().equals(session.getRoadmapId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Task does not belong to this session");
        }

        String status = request.status().trim().toUpperCase();
        if (!VALID_TASK_STATUSES.contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "Invalid task status: " + status);
        }

        ProjectLabTaskUpdateEntity update = taskUpdateRepository.findBySessionIdAndRoadmapTaskId(sessionId, taskId)
                .orElseGet(() -> new ProjectLabTaskUpdateEntity(UUID.randomUUID(), sessionId, taskId, status, null));
        update.setStatus(status);
        if (request.notes() != null) {
            update.setNotes(request.notes().trim());
        }
        ProjectLabTaskUpdateEntity saved = taskUpdateRepository.save(update);

        return new LabTaskDto(
                task.getId(), stage.getStageCode(), stage.getStageTitle(), task.getTitle(), task.getDescription(),
                saved.getStatus(), saved.getNotes(), task.getEstimatedMinutes(),
                jsonSupport.readStringList(task.getEndpointRefsJson())
        );
    }

    @Transactional
    public MentorChatResponseDto chat(UUID userId, UUID sessionId, MentorChatRequest request) {
        ProjectLabSessionEntity session = findOwnedSession(userId, sessionId);
        RoadmapDetailDto roadmap = roadmapService.getRoadmap(userId, false, session.getRoadmapId());
        ProblemStatementEntity problem = problemRepository.findById(roadmap.problemStatementId()).orElse(null);

        String stageCode = (request.currentStageCode() == null || request.currentStageCode().isBlank())
                ? "Q"
                : request.currentStageCode().trim().toUpperCase();
        String stageTitle = roadmap.stages().stream()
                .filter(s -> s.code().equals(stageCode))
                .map(RoadmapService.StageDto::title)
                .findFirst()
                .orElse("Implementation");

        String taskTitle = null;
        if (request.taskId() != null) {
            taskTitle = taskRepository.findById(request.taskId())
                    .map(RoadmapTaskEntity::getTitle)
                    .orElse(null);
        }

        ProjectLabContext context = new ProjectLabContext(
                session.getId(),
                roadmap.id(),
                problem != null ? problem.getTitle() : roadmap.title(),
                problem != null ? problem.getOfficialDescription() : "",
                stageCode,
                stageTitle,
                taskTitle,
                roadmap.inputs() != null ? roadmap.inputs().preferredStack() : List.of()
        );

        MentorChatResponseDto response = aiProvider.chatInProjectLab(context, request.taskId(), request.message().trim());

        messageRepository.save(new ProjectLabMessageEntity(
                UUID.randomUUID(), sessionId, "USER", stageCode, request.taskId(), request.message().trim(), null));
        messageRepository.save(new ProjectLabMessageEntity(
                UUID.randomUUID(), sessionId, "ASSISTANT", stageCode, request.taskId(),
                response.answer(), jsonSupport.writeJson(response)));

        return response;
    }

    private ProjectLabSessionEntity findOwnedSession(UUID userId, UUID sessionId) {
        ProjectLabSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Project Lab session not found"));
        if (!session.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to access this session");
        }
        return session;
    }

    private SessionSummaryDto toSessionSummary(ProjectLabSessionEntity s) {
        return new SessionSummaryDto(s.getId(), s.getRoadmapId(), s.getTitle(), s.getStatus(), s.getTargetDeadline(), s.getCreatedAt(), s.getUpdatedAt());
    }

    private ProgressDto computeProgress(List<LabTaskDto> tasks) {
        int total = tasks.size();
        int done = (int) tasks.stream().filter(t -> "DONE".equals(t.status())).count();
        int inProgress = (int) tasks.stream().filter(t -> "IN_PROGRESS".equals(t.status())).count();
        int blocked = (int) tasks.stream().filter(t -> "BLOCKED".equals(t.status())).count();
        int pct = total == 0 ? 0 : (int) Math.round((done * 100.0) / total);
        return new ProgressDto(total, done, inProgress, blocked, pct);
    }

    public record CreateSessionRequest(@NotNull UUID roadmapId, String title, Instant targetDeadline) {}

    public record UpdateLabTaskRequest(@NotBlank String status, String notes) {}

    public record MentorChatRequest(@NotBlank String message, String currentStageCode, UUID taskId) {}

    public record SessionSummaryDto(
            UUID id, UUID roadmapId, String title, String status,
            Instant targetDeadline, Instant createdAt, Instant updatedAt
    ) {}

    public record ProgressDto(int totalTasks, int doneTasks, int inProgressTasks, int blockedTasks, int completionPercent) {}

    public record LabTaskDto(
            UUID id, String stageCode, String stageTitle, String title, String description,
            String status, String notes, int estimatedMinutes, List<String> endpointRefs
    ) {}

    public record SessionDetailDto(SessionSummaryDto session, ProgressDto progress, List<LabTaskDto> tasks) {}

    public record ProjectLabOverviewDto(List<SessionSummaryDto> sessions, List<RoadmapSummaryDto> roadmaps) {}
}
