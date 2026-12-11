package com.hackorbit.opportunities.repository;

import com.hackorbit.opportunities.model.SourceEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceRepository extends JpaRepository<SourceEntity, UUID> {
    List<SourceEntity> findByEnabledTrueOrderByNameAsc();
}
