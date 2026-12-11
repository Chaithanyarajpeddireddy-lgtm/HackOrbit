package com.hackorbit.registrations;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "registration_documents")
public class RegistrationDocumentEntity {

    @Id
    private UUID id;

    @Column(name = "registration_id", nullable = false)
    private UUID registrationId;

    @Column(name = "document_type", nullable = false, length = 80)
    private String documentType;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_url", length = 512)
    private String fileUrl;

    @Column(name = "storage_key", length = 255)
    private String storageKey;

    @Column(name = "mime_type", length = 120)
    private String mimeType;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    protected RegistrationDocumentEntity() {}

    public RegistrationDocumentEntity(
            UUID id,
            UUID registrationId,
            String documentType,
            String fileName,
            String fileUrl,
            String storageKey,
            String mimeType
    ) {
        this.id = id;
        this.registrationId = registrationId;
        this.documentType = documentType;
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.storageKey = storageKey;
        this.mimeType = mimeType;
    }

    @PrePersist
    void onCreate() {
        this.uploadedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public UUID getId() { return id; }
    public UUID getRegistrationId() { return registrationId; }
    public String getDocumentType() { return documentType; }
    public String getFileName() { return fileName; }
    public String getFileUrl() { return fileUrl; }
    public String getStorageKey() { return storageKey; }
    public String getMimeType() { return mimeType; }
    public Instant getUploadedAt() { return uploadedAt; }
}
