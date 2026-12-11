package com.hackorbit.registrations;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationDocumentRepository extends JpaRepository<RegistrationDocumentEntity, UUID> {
    List<RegistrationDocumentEntity> findByRegistrationIdOrderByUploadedAtAsc(UUID registrationId);
}
