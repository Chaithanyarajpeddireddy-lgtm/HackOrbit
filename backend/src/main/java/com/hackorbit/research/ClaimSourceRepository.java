package com.hackorbit.research;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimSourceRepository extends JpaRepository<ClaimSourceEntity, UUID> {
    List<ClaimSourceEntity> findByClaimIdIn(List<UUID> claimIds);
}
