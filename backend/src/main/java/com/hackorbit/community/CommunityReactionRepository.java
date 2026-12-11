package com.hackorbit.community;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommunityReactionRepository extends JpaRepository<CommunityReactionEntity, UUID> {

    List<CommunityReactionEntity> findByPostId(UUID postId);

    Optional<CommunityReactionEntity> findByPostIdAndUserId(UUID postId, UUID userId);

    void deleteByPostIdAndUserId(UUID postId, UUID userId);
}
