package com.hackorbit.notifications;

import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.notifications.dto.MarkAllReadDto;
import com.hackorbit.notifications.dto.NotificationDto;
import com.hackorbit.notifications.dto.NotificationPreferencesDto;
import com.hackorbit.notifications.dto.UnreadCountDto;
import com.hackorbit.notifications.dto.UpdateNotificationPreferencesRequest;
import com.hackorbit.opportunities.model.SavedOpportunityEntity;
import com.hackorbit.opportunities.repository.SavedOpportunityRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferencesRepository preferencesRepository;
    private final SavedOpportunityRepository savedOpportunityRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            NotificationPreferencesRepository preferencesRepository,
            SavedOpportunityRepository savedOpportunityRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.preferencesRepository = preferencesRepository;
        this.savedOpportunityRepository = savedOpportunityRepository;
    }

    @Transactional(readOnly = true)
    public PageResponseDto<NotificationDto> listForUser(UUID userId, boolean unreadOnly, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PageRequest pageable = PageRequest.of(safePage, safeSize);
        Page<NotificationEntity> results = unreadOnly
                ? notificationRepository.findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(userId, pageable)
                : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponseDto.from(results.map(NotificationDto::from));
    }

    @Transactional(readOnly = true)
    public UnreadCountDto getUnreadCount(UUID userId) {
        return new UnreadCountDto(notificationRepository.countByUserIdAndReadAtIsNull(userId));
    }

    @Transactional
    public NotificationDto markRead(UUID userId, UUID notificationId) {
        NotificationEntity entity = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Notification not found"));
        if (!entity.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to access this notification");
        }
        if (entity.getReadAt() == null) {
            entity.setReadAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            entity = notificationRepository.save(entity);
        }
        return NotificationDto.from(entity);
    }

    @Transactional
    public MarkAllReadDto markAllRead(UUID userId) {
        int updated = notificationRepository.markAllRead(userId, Instant.now().truncatedTo(ChronoUnit.SECONDS));
        return new MarkAllReadDto(updated);
    }

    @Transactional(readOnly = true)
    public NotificationPreferencesDto getPreferences(UUID userId) {
        return preferencesRepository.findByUserId(userId)
                .map(NotificationPreferencesDto::from)
                .orElseGet(NotificationPreferencesDto::defaults);
    }

    @Transactional
    public NotificationPreferencesDto updatePreferences(UUID userId, UpdateNotificationPreferencesRequest request) {
        NotificationPreferencesEntity prefs = preferencesRepository.findByUserId(userId)
                .orElseGet(() -> new NotificationPreferencesEntity(UUID.randomUUID(), userId));
        if (request != null) {
            if (request.emailEnabled() != null) prefs.setEmailEnabled(request.emailEnabled());
            if (request.inAppEnabled() != null) prefs.setInAppEnabled(request.inAppEnabled());
            if (request.deadlineAlerts() != null) prefs.setDeadlineAlerts(request.deadlineAlerts());
            if (request.matchAlerts() != null) prefs.setMatchAlerts(request.matchAlerts());
            if (request.applicationAlerts() != null) prefs.setApplicationAlerts(request.applicationAlerts());
        }
        return NotificationPreferencesDto.from(preferencesRepository.save(prefs));
    }

    /**
     * Persists an in-app notification if the recipient's notification preferences allow this category.
     */
    @Transactional
    public void notifyUser(
            UUID userId,
            UUID opportunityId,
            String title,
            String message,
            NotificationType type
    ) {
        NotificationPreferencesEntity prefs = preferencesRepository.findByUserId(userId).orElse(null);
        if (prefs != null) {
            if (!prefs.isInAppEnabled()) {
                return;
            }
            if (type == NotificationType.DEADLINE_ALERT && !prefs.isDeadlineAlerts()) {
                return;
            }
            if (type == NotificationType.MATCH_ALERT && !prefs.isMatchAlerts()) {
                return;
            }
            if (type == NotificationType.APPLICATION_STATUS && !prefs.isApplicationAlerts()) {
                return;
            }
        }
        notificationRepository.save(new NotificationEntity(
                UUID.randomUUID(),
                userId,
                opportunityId,
                title,
                message,
                type
        ));
    }

    /**
     * Broadcasts an opportunity alert to all users who bookmarked the opportunity.
     */
    @Transactional
    public int notifySavedUsers(
            UUID opportunityId,
            String title,
            String message,
            NotificationType type
    ) {
        Set<UUID> seen = new HashSet<>();
        int notified = 0;
        for (SavedOpportunityEntity saved : savedOpportunityRepository.findByOpportunityId(opportunityId)) {
            if (seen.add(saved.getUserId())) {
                notifyUser(saved.getUserId(), opportunityId, title, message, type);
                notified++;
            }
        }
        return notified;
    }
}
