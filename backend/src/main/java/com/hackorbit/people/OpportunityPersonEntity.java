package com.hackorbit.people;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "opportunity_people")
public class OpportunityPersonEntity {

    @Id
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private PersonEntity person;

    @Column(name = "event_role", nullable = false, length = 32)
    private String eventRole;

    @Column(name = "evidence_source_id")
    private UUID evidenceSourceId;

    protected OpportunityPersonEntity() {}

    public UUID getId() { return id; }
    public UUID getOpportunityId() { return opportunityId; }
    public PersonEntity getPerson() { return person; }
    public String getEventRole() { return eventRole; }
    public UUID getEvidenceSourceId() { return evidenceSourceId; }
}
