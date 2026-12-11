package com.hackorbit.papers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "research_papers")
public class ResearchPaperEntity {

    @Id
    private UUID id;

    @Column(name = "problem_statement_id")
    private UUID problemStatementId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(name = "authors_json", columnDefinition = "TEXT")
    private String authorsJson;

    @Column(name = "abstract", columnDefinition = "TEXT")
    private String abstractText;

    @Column(name = "publication_date", length = 40)
    private String publicationDate;

    @Column(length = 120)
    private String doi;

    @Column(name = "paper_url", nullable = false, length = 512)
    private String paperUrl;

    @Column(length = 160)
    private String publisher;

    @Column(name = "relevance_explanation", columnDefinition = "TEXT")
    private String relevanceExplanation;

    @Column(name = "peer_reviewed", nullable = false)
    private boolean peerReviewed;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ResearchPaperEntity() {}

    public ResearchPaperEntity(
            UUID id,
            UUID problemStatementId,
            String title,
            String authorsJson,
            String abstractText,
            String publicationDate,
            String doi,
            String paperUrl,
            String publisher,
            String relevanceExplanation,
            boolean peerReviewed
    ) {
        this.id = id;
        this.problemStatementId = problemStatementId;
        this.title = title;
        this.authorsJson = authorsJson;
        this.abstractText = abstractText;
        this.publicationDate = publicationDate;
        this.doi = doi;
        this.paperUrl = paperUrl;
        this.publisher = publisher;
        this.relevanceExplanation = relevanceExplanation;
        this.peerReviewed = peerReviewed;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getProblemStatementId() { return problemStatementId; }
    public String getTitle() { return title; }
    public String getAuthorsJson() { return authorsJson; }
    public String getAbstractText() { return abstractText; }
    public String getPublicationDate() { return publicationDate; }
    public String getDoi() { return doi; }
    public String getPaperUrl() { return paperUrl; }
    public String getPublisher() { return publisher; }
    public String getRelevanceExplanation() { return relevanceExplanation; }
    public boolean isPeerReviewed() { return peerReviewed; }
    public Instant getCreatedAt() { return createdAt; }
}
