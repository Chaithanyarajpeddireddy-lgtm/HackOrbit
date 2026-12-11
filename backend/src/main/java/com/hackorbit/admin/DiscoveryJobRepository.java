package com.hackorbit.admin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscoveryJobRepository extends JpaRepository<DiscoveryJobEntity, UUID> {
    List<DiscoveryJobEntity> findAllByOrderByCreatedAtDesc();
    Optional<DiscoveryJobEntity> findByIdempotencyKey(String idempotencyKey);
    long countByStatus(String status);
    long countBySourceId(UUID sourceId);
    long countBySourceIdAndStatus(UUID sourceId, String status);
}
