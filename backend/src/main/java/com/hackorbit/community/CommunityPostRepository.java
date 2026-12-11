package com.hackorbit.community;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommunityPostRepository extends JpaRepository<CommunityPostEntity, UUID> {

    Page<CommunityPostEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<CommunityPostEntity> findByOpportunityIdOrderByCreatedAtDesc(UUID opportunityId, Pageable pageable);

    Page<CommunityPostEntity> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByCreatedAtDesc(
            String title, String content, Pageable pageable);
}
