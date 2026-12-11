package com.hackorbit.ai;

import com.hackorbit.ai.AiPayloads.ClaimInput;
import com.hackorbit.ai.AiPayloads.CodeExampleDto;
import com.hackorbit.ai.AiPayloads.DiscoveredPaperPayload;
import com.hackorbit.ai.AiPayloads.EventResearchPayload;
import com.hackorbit.ai.AiPayloads.GeneratedRoadmapPayload;
import com.hackorbit.ai.AiPayloads.GeneratedStagePayload;
import com.hackorbit.ai.AiPayloads.GeneratedTaskPayload;
import com.hackorbit.ai.AiPayloads.MentorChatResponseDto;
import com.hackorbit.ai.AiPayloads.NextActionDto;
import com.hackorbit.ai.AiPayloads.ProblemAnalysisPayload;
import com.hackorbit.ai.AiPayloads.ProjectLabContext;
import com.hackorbit.ai.AiPayloads.RoadmapInputsDto;
import com.hackorbit.ai.AiPayloads.SourceInput;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.opportunities.model.EventSourceEntity;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.problems.ProblemStatementEntity;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "mock", matchIfMissing = true)
public class MockAiProviderAdapter implements AiProviderPort {

    private final JsonSupport jsonSupport;

    public MockAiProviderAdapter(JsonSupport jsonSupport) {
        this.jsonSupport = jsonSupport;
    }

    @Override
    public String providerKey() {
        return "mock";
    }

    @Override
    public EventResearchPayload researchOpportunity(
            OpportunityEntity opportunity,
            List<ProblemStatementEntity> problems,
            List<EventSourceEntity> sources
    ) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        List<SourceInput> researchSources = new ArrayList<>();
        researchSources.add(new SourceInput(
                opportunity.getTitle() + " Official Page",
                opportunity.getOfficialUrl(),
                "Official Organizer",
                "OFFICIAL",
                now,
                "PRIMARY"
        ));
        for (EventSourceEntity es : sources) {
            if (!es.getSourceUrl().equals(opportunity.getOfficialUrl())) {
                researchSources.add(new SourceInput(
                        es.getSource().getName(),
                        es.getSourceUrl(),
                        es.getSource().getName(),
                        "PLATFORM",
                        es.getExtractedAt(),
                        "SECONDARY"
                ));
            }
        }

        Map<String, Object> sections = new LinkedHashMap<>();
        sections.put("officialEvent", Map.of(
                "title", opportunity.getTitle(),
                "officialUrl", opportunity.getOfficialUrl(),
                "registrationDeadline", opportunity.getRegistrationDeadline() != null ? opportunity.getRegistrationDeadline().toString() : "NOT_PUBLIC",
                "teamSizeMin", opportunity.getTeamSizeMin() != null ? opportunity.getTeamSizeMin() : "NOT_PUBLIC",
                "teamSizeMax", opportunity.getTeamSizeMax() != null ? opportunity.getTeamSizeMax() : "NOT_PUBLIC"
        ));
        sections.put("judgingCriteria", jsonSupport.readStringList(opportunity.getJudgingCriteriaJson()));
        sections.put("problemStatements", problems.stream().map(ProblemStatementEntity::getTitle).toList());
        sections.put("travelReimbursement", "NOT_PUBLIC");

        List<ClaimInput> claims = List.of(
                new ClaimInput(
                        "Official event URL is " + opportunity.getOfficialUrl(),
                        "OFFICIAL_URL",
                        "OFFICIAL_FACT",
                        0.99,
                        "VERIFIED_OFFICIAL",
                        List.of(0)
                ),
                new ClaimInput(
                        "Judging criteria verified against event page",
                        "JUDGING_CRITERIA",
                        "OFFICIAL_FACT",
                        0.95,
                        "VERIFIED_OFFICIAL",
                        List.of(0)
                ),
                new ClaimInput(
                        "Prioritize modular architecture and verifiable citations for MVP execution",
                        "EXECUTION_ADVICE",
                        "AI_RECOMMENDATION",
                        0.85,
                        "UNVERIFIED",
                        List.of()
                )
        );
        return new EventResearchPayload(sections, researchSources, claims);
    }

    @Override
    public ProblemAnalysisPayload analyzeProblem(ProblemStatementEntity problem, OpportunityEntity opportunity) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        List<String> criteria = jsonSupport.readStringList(opportunity.getJudgingCriteriaJson());
        if (criteria.isEmpty()) {
            criteria = List.of("Technical Execution", "Problem Fit", "Demo Quality");
        }
        String sourceUrl = problem.getSourceUrl() != null ? problem.getSourceUrl() : opportunity.getOfficialUrl();

        return new ProblemAnalysisPayload(
                problem.getOfficialDescription(),
                "Build a verifiable, end-to-end solution aligned directly with: " + problem.getTitle(),
                List.of("Primary challenge end-users", "Domain reviewers / judges"),
                List.of(
                        "Preserve official input submissions without fabrication",
                        "Provide clear source/policy citations for factual outputs"
                ),
                List.of(
                        "Official rules and submission deadline are hard constraints",
                        "Must deliver a working testable MVP within hackathon hours"
                ),
                criteria,
                List.of("All external data sources are accessed within rate limits and ToS"),
                List.of(problem.getCategory() != null ? problem.getCategory() : "Software Engineering", "REST APIs", "PostgreSQL"),
                List.of("Scope creep across non-core features", "External API rate limits during live demo"),
                List.of("Are offline demo fixtures prepared in case external APIs throttle?"),
                List.of(new SourceInput(
                        problem.getTitle() + " Official Specification",
                        sourceUrl,
                        "Official Organizer",
                        "OFFICIAL",
                        now,
                        "PRIMARY"
                ))
        );
    }

    @Override
    public List<DiscoveredPaperPayload> discoverPapers(ProblemStatementEntity problem) {
        String topic = problem.getCategory() != null ? problem.getCategory() : "Software Systems";
        return List.of(
                new DiscoveredPaperPayload(
                        "Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks",
                        List.of("Patrick Lewis", "Ethan Perez", "Aleksandra Piktus"),
                        "Demonstrates grounding generative outputs in retrieved non-parametric evidence to reduce unsupported claims.",
                        "2020-05-22",
                        "10.48550/arXiv.2005.11401",
                        "https://arxiv.org/abs/2005.11401",
                        "arXiv (Preprint)",
                        "Directly applicable to preserving source provenance and policy citations in " + topic + ".",
                        false
                ),
                new DiscoveredPaperPayload(
                        "Spring Security Reference Architecture & JWT Best Practices",
                        List.of("Spring Engineering Team"),
                        "Official reference documentation on stateless bearer authentication, RBAC, and validation boundaries.",
                        "2025-01-15",
                        null,
                        "https://docs.spring.io/spring-security/reference/",
                        "Spring.io Official Docs",
                        "Establishes secure API gateway patterns for backend implementation.",
                        false
                )
        );
    }

    @Override
    public GeneratedRoadmapPayload generateRoadmap(
            ProblemStatementEntity problem,
            OpportunityEntity opportunity,
            RoadmapInputsDto inputs
    ) {
        String stackText = (inputs.preferredStack() == null || inputs.preferredStack().isEmpty())
                ? "Java, Spring Boot, React, PostgreSQL"
                : String.join(", ", inputs.preferredStack());
        boolean hasMl = stackText.toLowerCase(Locale.ROOT).contains("ai")
                || stackText.toLowerCase(Locale.ROOT).contains("ml")
                || stackText.toLowerCase(Locale.ROOT).contains("python")
                || (problem.getCategory() != null && problem.getCategory().equalsIgnoreCase("AI"));

        int totalBudgetMins = Math.max(120, inputs.availableHours() * 60);
        int perActiveStageMins = Math.max(20, Math.min(90, totalBudgetMins / 25));

        List<StageTemplate> templates = List.of(
                new StageTemplate("A", "Analyze official challenge", List.of(), List.of("/api/v1/problems/{id}", "/api/v1/problems/{id}/analysis")),
                new StageTemplate("B", "Define users and problem", List.of("A"), List.of("/api/v1/problems/{id}/analysis")),
                new StageTemplate("C", "Research existing work", List.of("A", "B"), List.of("/api/v1/problems/{id}/papers")),
                new StageTemplate("D", "Assumptions and risks", List.of("B"), List.of("/api/v1/hackathons/{id}/intelligence")),
                new StageTemplate("E", "Compare solution approaches", List.of("C", "D"), List.of("/api/v1/problems/{id}/analysis")),
                new StageTemplate("F", "Scope MVP and differentiator", List.of("E"), List.of("/api/v1/problems/{id}/roadmaps")),
                new StageTemplate("G", "Requirements and acceptance criteria", List.of("F"), List.of("/api/v1/roadmaps/{id}")),
                new StageTemplate("H", "Architecture and data flow", List.of("G"), List.of("/api/v1/health", "/api/v1/opportunities")),
                new StageTemplate("I", "Stack and rationale", List.of("H"), List.of("/api/v1/skills")),
                new StageTemplate("J", "Database and migrations", List.of("H", "I"), List.of("/api/v1/opportunities", "/api/v1/users/me")),
                new StageTemplate("K", "REST API and endpoint contracts", List.of("J"), List.of("/api/v1/auth/login", "/api/v1/opportunities", "/api/v1/explore/globe")),
                new StageTemplate("L", "UI/UX and user journeys", List.of("G", "K"), List.of("/api/v1/explore/globe", "/api/v1/explore/filters")),
                new StageTemplate("M", "AI/ML design and evaluation", List.of("H"), List.of("/api/v1/hackathons/{id}/research", "/api/v1/problems/{id}/analyze")),
                new StageTemplate("N", "Integrations and dependencies", List.of("K"), List.of("/api/v1/sources", "/api/v1/opportunities/{id}/calendar")),
                new StageTemplate("O", "Milestones and task breakdown", List.of("K", "L"), List.of("/api/v1/project-lab/sessions")),
                new StageTemplate("P", "Team roles and ownership", List.of("O"), List.of("/api/v1/users/me")),
                new StageTemplate("Q", "Implementation steps and code guidance", List.of("J", "K", "P"), List.of("/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/project-lab/sessions/{id}/chat")),
                new StageTemplate("R", "Testing and quality gates", List.of("Q"), List.of("/api/v1/health")),
                new StageTemplate("S", "Security, privacy and responsible use", List.of("Q"), List.of("/api/v1/auth/me", "/api/v1/auth/refresh")),
                new StageTemplate("T", "Deployment and environment", List.of("R", "S"), List.of("/api/v1/health")),
                new StageTemplate("U", "Monitoring and error handling", List.of("T"), List.of("/api/v1/health")),
                new StageTemplate("V", "Demo and sample data", List.of("T"), List.of("/api/v1/explore/globe", "/api/v1/hackathons/{id}")),
                new StageTemplate("W", "Pitch and judging alignment", List.of("V"), List.of("/api/v1/hackathons/{id}/intelligence")),
                new StageTemplate("X", "Submission checklist", List.of("W"), List.of("/api/v1/opportunities/{id}/register", "/api/v1/registrations/{id}/documents")),
                new StageTemplate("Y", "Post-hackathon improvements", List.of("X"), List.of("/api/v1/community/posts")),
                new StageTemplate("Z", "Final release checklist", List.of("R", "S", "X"), List.of("/api/v1/health"))
        );

        List<GeneratedStagePayload> stages = new ArrayList<>();
        for (int i = 0; i < templates.size(); i++) {
            StageTemplate t = templates.get(i);
            boolean applicable = !"M".equals(t.code()) || hasMl;
            String naReason = applicable ? null : "Selected stack and non-AI problem track do not require custom ML modeling.";
            int estMins = applicable ? perActiveStageMins : 0;

            List<GeneratedTaskPayload> tasks = applicable
                    ? List.of(
                            new GeneratedTaskPayload(
                                    t.code() + "1: " + t.title() + " — Core Deliverable",
                                    "Execute stage " + t.code() + " using stack (" + stackText + ") for " + problem.getTitle(),
                                    1,
                                    Math.max(10, estMins / 2),
                                    inputs.includeCodeGuidance() ? "Follow official endpoint contracts and keep DTOs separate from JPA entities." : null,
                                    t.endpointRefs()
                            ),
                            new GeneratedTaskPayload(
                                    t.code() + "2: Verify Stage " + t.code() + " Acceptance Criteria",
                                    "Validate outputs and document evidence before moving forward.",
                                    2,
                                    Math.max(10, estMins - Math.max(10, estMins / 2)),
                                    null,
                                    t.endpointRefs()
                            )
                    )
                    : List.of();

            stages.add(new GeneratedStagePayload(
                    t.code(),
                    t.title(),
                    i + 1,
                    applicable,
                    naReason,
                    applicable
                            ? "Complete " + t.title().toLowerCase(Locale.ROOT) + " for " + problem.getTitle() + " (" + inputs.skillLevel() + " track)."
                            : "Marked NOT_APPLICABLE: " + naReason,
                    t.deps(),
                    List.of(
                            "Review official requirements from " + opportunity.getTitle(),
                            "Implement stage deliverables using " + stackText,
                            "Verify against stage acceptance criteria"
                    ),
                    List.of(t.title() + " specification & verified artifact"),
                    List.of("Outputs align with official rules and pass automated/manual verification"),
                    estMins,
                    t.deps(),
                    t.endpointRefs(),
                    List.of("Time overrun if non-MVP enhancements are added before Stage Q passes"),
                    List.of(opportunity.getOfficialUrl()),
                    tasks
            ));
        }

        return new GeneratedRoadmapPayload("A–Z Roadmap: " + problem.getTitle(), stages);
    }

    @Override
    public MentorChatResponseDto chatInProjectLab(ProjectLabContext context, UUID activeTaskId, String userMessage) {
        String stage = context.currentStageCode() != null ? context.currentStageCode() : "Q";
        String stack = (context.preferredStack() == null || context.preferredStack().isEmpty())
                ? "Java, Spring Boot, React, PostgreSQL"
                : String.join(", ", context.preferredStack());
        String taskLabel = context.activeTaskTitle() != null ? context.activeTaskTitle() : "active stage task";

        String answer = "For Stage " + stage + " (" + taskLabel + ") using " + stack + ": "
                + "keep your implementation aligned with the official challenge constraints (" + context.problemTitle() + "). "
                + "Verify your request/response DTOs against docs/api.md, ensure JWT protection is enforced where required, "
                + "and only mark the task DONE after running integration tests or smoke checks.";

        List<String> refs = userMessage.toLowerCase(Locale.ROOT).contains("auth")
                ? List.of("POST /api/v1/auth/login", "POST /api/v1/auth/register", "GET /api/v1/auth/me")
                : List.of("GET /api/v1/problems/{id}/analysis", "GET /api/v1/roadmaps/{id}", "PATCH /api/v1/project-lab/sessions/{id}/tasks/{taskId}");

        return new MentorChatResponseDto(
                answer,
                activeTaskId != null
                        ? List.of(new NextActionDto("Review and test: " + taskLabel, activeTaskId))
                        : List.of(),
                List.of(new CodeExampleDto(
                        "java",
                        "Stateless JWT Endpoint Pattern",
                        "@GetMapping(\"/api/v1/auth/me\")\npublic ResponseEntity<ApiResponse<UserProfileDto>> me(@AuthenticationPrincipal AuthenticatedPrincipal principal) {\n    return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(principal.userId())));\n}"
                )),
                refs,
                List.of("docs/api.md", "docs/knowledgebased.md")
        );
    }

    private record StageTemplate(String code, String title, List<String> deps, List<String> endpointRefs) {}
}
