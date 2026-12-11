package com.hackorbit.notifications;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationPreferencesRepository extends JpaRepository<NotificationPreferencesEntity, UUID> {
    Optional<NotificationPreferencesEntity> findByUserId(UUID userId);
}
