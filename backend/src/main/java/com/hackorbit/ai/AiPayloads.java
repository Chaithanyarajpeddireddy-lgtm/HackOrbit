package com.hackorbit.ai;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AiPayloads {

    private AiPayloads() {}

    public record SourceInput(
            String title,
            String url,
            String publisher,
            String sourceType,
            Instant accessedAt,
            String authorityLevel
    ) {}

    public record ClaimInput(
            String claimText,
            String claimType,
            String informationClass,
            double confidence,
            String verificationStatus,
            List<Integer> sourceIndices
    ) {}

    public record EventResearchPayload(
            Map<String, Object> sections,
            List<SourceInput> sources,
            List<ClaimInput> claims
    ) {}

    public record ProblemAnalysisPayload(
            String officialWording,
            String interpretation,
            List<String> targetUsers,
            List<String> officialRequirements,
            List<String> constraints,
            List<String> evaluationCriteria,
            List<String> assumptions,
            List<String> technicalDomains,
            List<String> risks,
            List<String> openQuestions,
            List<SourceInput> citedSources
    ) {}

    public record DiscoveredPaperPayload(
            String title,
            List<String> authors,
            String abstractText,
            String publicationDate,
            String doi,
            String paperUrl,
            String publisher,
            String relevanceExplanation,
            boolean peerReviewed
    ) {}

    public record RoadmapInputsDto(
            int teamSize,
            int availableHours,
            String skillLevel,
            List<String> preferredStack,
            List<String> constraints,
            boolean includeCodeGuidance
    ) {}

    public record GeneratedTaskPayload(
            String title,
            String description,
            int taskOrder,
            int estimatedMinutes,
            String technicalNotes,
            List<String> endpointRefs
    ) {}

    public record GeneratedStagePayload(
            String code,
            String title,
            int order,
            boolean applicable,
            String notApplicableReason,
            String objective,
            List<String> prerequisites,
            List<String> instructions,
            List<String> deliverables,
            List<String> acceptanceCriteria,
            int estimatedMinutes,
            List<String> dependencyCodes,
            List<String> endpointRefs,
            List<String> risks,
            List<String> sources,
            List<GeneratedTaskPayload> tasks
    ) {}

    public record GeneratedRoadmapPayload(
            String title,
            List<GeneratedStagePayload> stages
    ) {}

    public record ProjectLabContext(
            UUID sessionId,
            UUID roadmapId,
            String problemTitle,
            String officialDescription,
            String currentStageCode,
            String currentStageTitle,
            String activeTaskTitle,
            List<String> preferredStack
    ) {}

    public record NextActionDto(String title, UUID taskId) {}

    public record CodeExampleDto(String language, String title, String snippet) {}

    public record MentorChatResponseDto(
            String answer,
            List<NextActionDto> nextActions,
            List<CodeExampleDto> codeExamples,
            List<String> endpointRefs,
            List<String> sources
    ) {}
}
