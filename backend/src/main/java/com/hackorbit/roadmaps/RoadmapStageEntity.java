package com.hackorbit.roadmaps;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "roadmap_stages")
public class RoadmapStageEntity {

    @Id
    private UUID id;

    @Column(name = "roadmap_id", nullable = false)
    private UUID roadmapId;

    @Column(name = "stage_code", nullable = false, length = 4)
    private String stageCode;

    @Column(name = "stage_title", nullable = false, length = 200)
    private String stageTitle;

    @Column(name = "stage_order", nullable = false)
    private int stageOrder;

    @Column(nullable = false)
    private boolean applicable = true;

    @Column(name = "not_applicable_reason", columnDefinition = "TEXT")
    private String notApplicableReason;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String objective;

    @Column(name = "prerequisites_json", columnDefinition = "TEXT")
    private String prerequisitesJson;

    @Column(name = "instructions_json", columnDefinition = "TEXT")
    private String instructionsJson;

    @Column(name = "deliverables_json", columnDefinition = "TEXT")
    private String deliverablesJson;

    @Column(name = "acceptance_criteria_json", columnDefinition = "TEXT")
    private String acceptanceCriteriaJson;

    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Column(name = "dependency_codes_json", columnDefinition = "TEXT")
    private String dependencyCodesJson;

    @Column(name = "endpoint_refs_json", columnDefinition = "TEXT")
    private String endpointRefsJson;

    @Column(name = "risks_json", columnDefinition = "TEXT")
    private String risksJson;

    @Column(name = "sources_json", columnDefinition = "TEXT")
    private String sourcesJson;

    protected RoadmapStageEntity() {}

    public RoadmapStageEntity(
            UUID id, UUID roadmapId, String stageCode, String stageTitle, int stageOrder,
            boolean applicable, String notApplicableReason, String objective,
            String prerequisitesJson, String instructionsJson, String deliverablesJson,
            String acceptanceCriteriaJson, int estimatedMinutes, String dependencyCodesJson,
            String endpointRefsJson, String risksJson, String sourcesJson
    ) {
        this.id = id;
        this.roadmapId = roadmapId;
        this.stageCode = stageCode;
        this.stageTitle = stageTitle;
        this.stageOrder = stageOrder;
        this.applicable = applicable;
        this.notApplicableReason = notApplicableReason;
        this.objective = objective;
        this.prerequisitesJson = prerequisitesJson;
        this.instructionsJson = instructionsJson;
        this.deliverablesJson = deliverablesJson;
        this.acceptanceCriteriaJson = acceptanceCriteriaJson;
        this.estimatedMinutes = estimatedMinutes;
        this.dependencyCodesJson = dependencyCodesJson;
        this.endpointRefsJson = endpointRefsJson;
        this.risksJson = risksJson;
        this.sourcesJson = sourcesJson;
    }

    public UUID getId() { return id; }
    public UUID getRoadmapId() { return roadmapId; }
    public String getStageCode() { return stageCode; }
    public String getStageTitle() { return stageTitle; }
    public int getStageOrder() { return stageOrder; }
    public boolean isApplicable() { return applicable; }
    public String getNotApplicableReason() { return notApplicableReason; }
    public String getObjective() { return objective; }
    public String getPrerequisitesJson() { return prerequisitesJson; }
    public String getInstructionsJson() { return instructionsJson; }
    public String getDeliverablesJson() { return deliverablesJson; }
    public String getAcceptanceCriteriaJson() { return acceptanceCriteriaJson; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public String getDependencyCodesJson() { return dependencyCodesJson; }
    public String getEndpointRefsJson() { return endpointRefsJson; }
    public String getRisksJson() { return risksJson; }
    public String getSourcesJson() { return sourcesJson; }
}
