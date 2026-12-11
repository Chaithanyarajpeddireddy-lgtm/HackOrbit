package com.hackorbit.certificates;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<CertificateEntity, UUID> {

    List<CertificateEntity> findByUserIdOrderByIssuedAtDesc(UUID userId);

    Optional<CertificateEntity> findByCertificateCodeIgnoreCase(String certificateCode);

    boolean existsByCertificateCodeIgnoreCase(String certificateCode);
}
