package com.hackorbit.organizations;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "opportunity_organizations")
public class OpportunityOrganizationEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private OrganizationEntity organization;

    @Column(name = "relationship_type", nullable = false, length = 32)
    private String relationshipType;

    @Column(name = "evidence_source_id")
    private UUID evidenceSourceId;

    protected OpportunityOrganizationEntity() {}

    public UUID getId() { return id; }
    public UUID getOpportunityId() { return opportunityId; }
    public OrganizationEntity getOrganization() { return organization; }
    public String getRelationshipType() { return relationshipType; }
    public UUID getEvidenceSourceId() { return evidenceSourceId; }
}
