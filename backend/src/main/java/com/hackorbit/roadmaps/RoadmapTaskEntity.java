package com.hackorbit.roadmaps;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "roadmap_tasks")
public class RoadmapTaskEntity {

    @Id
    private UUID id;

    @Column(name = "stage_id", nullable = false)
    private UUID stageId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "task_order", nullable = false)
    private int taskOrder;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Column(name = "dependency_ids_json", columnDefinition = "TEXT")
    private String dependencyIdsJson;

    @Column(name = "technical_notes", columnDefinition = "TEXT")
    private String technicalNotes;

    @Column(name = "endpoint_refs_json", columnDefinition = "TEXT")
    private String endpointRefsJson;

    protected RoadmapTaskEntity() {}

    public RoadmapTaskEntity(
            UUID id, UUID stageId, String title, String description, int taskOrder,
            String status, int estimatedMinutes, String dependencyIdsJson,
            String technicalNotes, String endpointRefsJson
    ) {
        this.id = id;
        this.stageId = stageId;
        this.title = title;
        this.description = description;
        this.taskOrder = taskOrder;
        this.status = status;
        this.estimatedMinutes = estimatedMinutes;
        this.dependencyIdsJson = dependencyIdsJson;
        this.technicalNotes = technicalNotes;
        this.endpointRefsJson = endpointRefsJson;
    }

    public UUID getId() { return id; }
    public UUID getStageId() { return stageId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getTaskOrder() { return taskOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public String getDependencyIdsJson() { return dependencyIdsJson; }
    public String getTechnicalNotes() { return technicalNotes; }
    public String getEndpointRefsJson() { return endpointRefsJson; }
}
