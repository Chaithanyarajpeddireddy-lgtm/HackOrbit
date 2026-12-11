package com.hackorbit.registrations.dto;

import com.hackorbit.registrations.RegistrationDocumentEntity;
import java.time.Instant;
import java.util.UUID;

public record RegistrationDocumentDto(
        UUID id,
        String documentType,
        String fileName,
        String fileUrl,
        String storageKey,
        String mimeType,
        Instant uploadedAt
) {
    public static RegistrationDocumentDto from(RegistrationDocumentEntity doc) {
        return new RegistrationDocumentDto(
                doc.getId(),
                doc.getDocumentType(),
                doc.getFileName(),
                doc.getFileUrl(),
                doc.getStorageKey(),
                doc.getMimeType(),
                doc.getUploadedAt()
        );
    }
}
