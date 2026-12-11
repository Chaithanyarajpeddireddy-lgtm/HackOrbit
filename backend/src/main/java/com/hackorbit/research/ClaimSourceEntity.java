package com.hackorbit.research;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "claim_sources")
public class ClaimSourceEntity {

    @Id
    private UUID id;

    @Column(name = "claim_id", nullable = false)
    private UUID claimId;

    @Column(name = "research_source_id", nullable = false)
    private UUID researchSourceId;

    @Column(name = "support_type", nullable = false, length = 48)
    private String supportType;

    protected ClaimSourceEntity() {}

    public ClaimSourceEntity(UUID id, UUID claimId, UUID researchSourceId, String supportType) {
        this.id = id;
        this.claimId = claimId;
        this.researchSourceId = researchSourceId;
        this.supportType = supportType;
    }

    public UUID getId() { return id; }
    public UUID getClaimId() { return claimId; }
    public UUID getResearchSourceId() { return researchSourceId; }
    public String getSupportType() { return supportType; }
}
