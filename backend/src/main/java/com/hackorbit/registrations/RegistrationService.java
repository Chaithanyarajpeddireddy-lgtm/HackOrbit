package com.hackorbit.registrations;

import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.notifications.NotificationService;
import com.hackorbit.notifications.NotificationType;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.model.RegistrationStatus;
import com.hackorbit.opportunities.service.OpportunityMapper;
import com.hackorbit.opportunities.service.OpportunityQueryService;
import com.hackorbit.registrations.dto.DocumentInputDto;
import com.hackorbit.registrations.dto.RegisterOpportunityRequest;
import com.hackorbit.registrations.dto.RegistrationDocumentDto;
import com.hackorbit.registrations.dto.RegistrationDto;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final OpportunityRegistrationRepository registrationRepository;
    private final RegistrationDocumentRepository documentRepository;
    private final OpportunityQueryService opportunityQueryService;
    private final OpportunityMapper opportunityMapper;
    private final NotificationService notificationService;

    public RegistrationService(
            OpportunityRegistrationRepository registrationRepository,
            RegistrationDocumentRepository documentRepository,
            OpportunityQueryService opportunityQueryService,
            OpportunityMapper opportunityMapper,
            NotificationService notificationService
    ) {
        this.registrationRepository = registrationRepository;
        this.documentRepository = documentRepository;
        this.opportunityQueryService = opportunityQueryService;
        this.opportunityMapper = opportunityMapper;
        this.notificationService = notificationService;
    }

    @Transactional
    public RegistrationDto register(
            UUID userId,
            UUID opportunityId,
            OpportunityType expectedType,
            RegisterOpportunityRequest request
    ) {
        OpportunityEntity opp = opportunityQueryService.findEntityOrThrow(opportunityId, expectedType);
        if (opp.getRegistrationStatus() == RegistrationStatus.CLOSED) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "Registration is closed for this opportunity");
        }

        OpportunityRegistrationEntity existing = registrationRepository
                .findByUserIdAndOpportunityId(userId, opportunityId)
                .orElse(null);

        OpportunityRegistrationEntity reg;
        if (existing != null) {
            if (existing.getStatus() != ApplicationStatus.WITHDRAWN) {
                throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT,
                        "You have already applied to this opportunity");
            }
            existing.setStatus(ApplicationStatus.PENDING);
            existing.setTeamName(trimOrNull(request != null ? request.teamName() : null));
            existing.setNotes(trimOrNull(request != null ? request.notes() : null));
            existing.setSubmittedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
            existing.setReviewedAt(null);
            reg = registrationRepository.save(existing);
        } else {
            reg = registrationRepository.save(new OpportunityRegistrationEntity(
                    UUID.randomUUID(),
                    userId,
                    opp,
                    ApplicationStatus.PENDING,
                    trimOrNull(request != null ? request.teamName() : null),
                    trimOrNull(request != null ? request.notes() : null)
            ));
        }

        if (request != null && request.documents() != null) {
            for (DocumentInputDto doc : request.documents()) {
                saveDocument(reg.getId(), doc);
            }
        }
        return toDto(reg);
    }

    @Transactional
    public RegistrationDocumentDto addDocument(UUID userId, UUID registrationId, DocumentInputDto input) {
        OpportunityRegistrationEntity reg = findOwnedRegistration(userId, registrationId);
        if (reg.getStatus() == ApplicationStatus.WITHDRAWN || reg.getStatus() == ApplicationStatus.REJECTED) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT,
                    "Cannot attach documents to a " + reg.getStatus().name() + " registration");
        }
        return RegistrationDocumentDto.from(saveDocument(reg.getId(), input));
    }

    @Transactional
    public RegistrationDto withdraw(UUID userId, UUID registrationId) {
        OpportunityRegistrationEntity reg = findOwnedRegistration(userId, registrationId);
        if (reg.getStatus() == ApplicationStatus.WITHDRAWN || reg.getStatus() == ApplicationStatus.REJECTED) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT,
                    "Registration is already " + reg.getStatus().name());
        }
        reg.setStatus(ApplicationStatus.WITHDRAWN);
        return toDto(registrationRepository.save(reg));
    }

    @Transactional(readOnly = true)
    public List<RegistrationDto> getMyApplications(UUID userId) {
        return registrationRepository.findByUserIdOrderBySubmittedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RegistrationDto> getMyRegisteredHackathons(UUID userId) {
        return registrationRepository
                .findByUserIdAndOpportunityOpportunityTypeAndStatusNotOrderBySubmittedAtDesc(
                        userId, OpportunityType.HACKATHON, ApplicationStatus.WITHDRAWN)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public RegistrationDto updateStatusByAdmin(UUID registrationId, ApplicationStatus newStatus) {
        if (newStatus != ApplicationStatus.APPROVED && newStatus != ApplicationStatus.REJECTED
                && newStatus != ApplicationStatus.PENDING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "Invalid admin review status");
        }
        OpportunityRegistrationEntity reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Registration not found"));
        reg.setStatus(newStatus);
        reg.setReviewedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        OpportunityRegistrationEntity saved = registrationRepository.save(reg);
        notificationService.notifyUser(
                saved.getUserId(),
                saved.getOpportunity().getId(),
                "Application status updated: " + newStatus.name(),
                "Your application for \"" + saved.getOpportunity().getTitle() + "\" is now " + newStatus.name() + ".",
                NotificationType.APPLICATION_STATUS
        );
        return toDto(saved);
    }

    private OpportunityRegistrationEntity findOwnedRegistration(UUID userId, UUID registrationId) {
        OpportunityRegistrationEntity reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Registration not found"));
        if (!reg.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to modify this registration");
        }
        return reg;
    }

    private RegistrationDocumentEntity saveDocument(UUID registrationId, DocumentInputDto doc) {
        return documentRepository.save(new RegistrationDocumentEntity(
                UUID.randomUUID(),
                registrationId,
                doc.documentType().trim(),
                doc.fileName().trim(),
                trimOrNull(doc.fileUrl()),
                trimOrNull(doc.storageKey()),
                trimOrNull(doc.mimeType())
        ));
    }

    private RegistrationDto toDto(OpportunityRegistrationEntity reg) {
        List<RegistrationDocumentDto> docs = documentRepository
                .findByRegistrationIdOrderByUploadedAtAsc(reg.getId()).stream()
                .map(RegistrationDocumentDto::from)
                .toList();
        return new RegistrationDto(
                reg.getId(),
                reg.getUserId(),
                reg.getStatus(),
                reg.getTeamName(),
                reg.getNotes(),
                reg.getSubmittedAt(),
                reg.getReviewedAt(),
                reg.getUpdatedAt(),
                opportunityMapper.toSummary(reg.getOpportunity()),
                docs
        );
    }

    private static String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
