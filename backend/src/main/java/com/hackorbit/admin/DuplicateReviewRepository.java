package com.hackorbit.admin;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DuplicateReviewRepository extends JpaRepository<DuplicateReviewItemEntity, UUID> {
    List<DuplicateReviewItemEntity> findAllByOrderByCreatedAtDesc();
    List<DuplicateReviewItemEntity> findByStatusOrderByCreatedAtDesc(String status);
    long countByStatus(String status);
}
