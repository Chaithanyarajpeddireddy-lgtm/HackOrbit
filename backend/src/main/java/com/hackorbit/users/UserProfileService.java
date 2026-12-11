package com.hackorbit.users;

import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.SavedOpportunityEntity;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.opportunities.repository.SavedOpportunityRepository;
import com.hackorbit.opportunities.service.OpportunityMapper;
import com.hackorbit.skills.AddUserSkillRequest;
import com.hackorbit.skills.SkillEntity;
import com.hackorbit.skills.SkillRepository;
import com.hackorbit.skills.UserSkillDto;
import com.hackorbit.skills.UserSkillEntity;
import com.hackorbit.skills.UserSkillRepository;
import com.hackorbit.users.dto.UpdatePreferencesRequest;
import com.hackorbit.users.dto.UpdateProfileRequest;
import com.hackorbit.users.dto.UserPreferencesDto;
import com.hackorbit.users.dto.UserProfileDto;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    private final UserRepository userRepository;
    private final UserPreferencesRepository preferencesRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final OpportunityRepository opportunityRepository;
    private final SavedOpportunityRepository savedOpportunityRepository;
    private final OpportunityMapper opportunityMapper;
    private final JsonSupport jsonSupport;

    public UserProfileService(
            UserRepository userRepository,
            UserPreferencesRepository preferencesRepository,
            SkillRepository skillRepository,
            UserSkillRepository userSkillRepository,
            OpportunityRepository opportunityRepository,
            SavedOpportunityRepository savedOpportunityRepository,
            OpportunityMapper opportunityMapper,
            JsonSupport jsonSupport
    ) {
        this.userRepository = userRepository;
        this.preferencesRepository = preferencesRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.opportunityRepository = opportunityRepository;
        this.savedOpportunityRepository = savedOpportunityRepository;
        this.opportunityMapper = opportunityMapper;
        this.jsonSupport = jsonSupport;
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(UUID userId) {
        UserEntity user = findUser(userId);
        return toProfileDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(UUID userId, UpdateProfileRequest request) {
        UserEntity user = findUser(userId);
        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name().trim());
        }
        if (request.bio() != null) {
            user.setBio(request.bio().trim());
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl().trim());
        }
        if (request.location() != null) {
            user.setLocation(request.location().trim());
        }
        if (request.interests() != null) {
            user.setInterestsJson(jsonSupport.writeJson(request.interests()));
        }
        if (request.personalInfo() != null) {
            user.setPersonalInfoJson(jsonSupport.writeJson(request.personalInfo()));
        }
        return toProfileDto(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserPreferencesDto getPreferences(UUID userId) {
        return preferencesRepository.findByUserId(userId)
                .map(this::toPreferencesDto)
                .orElse(new UserPreferencesDto(List.of(), List.of(), List.of(), List.of(), null, null));
    }

    @Transactional
    public UserPreferencesDto updatePreferences(UUID userId, UpdatePreferencesRequest request) {
        UserPreferencesEntity prefs = preferencesRepository.findByUserId(userId)
                .orElseGet(() -> new UserPreferencesEntity(UUID.randomUUID(), userId));
        if (request.preferredModes() != null) {
            prefs.setPreferredModesJson(jsonSupport.writeJson(request.preferredModes()));
        }
        if (request.preferredCategories() != null) {
            prefs.setPreferredCategoriesJson(jsonSupport.writeJson(request.preferredCategories()));
        }
        if (request.preferredCountries() != null) {
            prefs.setPreferredCountriesJson(jsonSupport.writeJson(request.preferredCountries()));
        }
        if (request.preferredOpportunityTypes() != null) {
            prefs.setPreferredOpportunityTypesJson(jsonSupport.writeJson(request.preferredOpportunityTypes()));
        }
        if (request.minPrize() != null) {
            prefs.setMinPrize(request.minPrize());
        }
        return toPreferencesDto(preferencesRepository.save(prefs));
    }

    @Transactional(readOnly = true)
    public List<UserSkillDto> getUserSkills(UUID userId) {
        return userSkillRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(UserSkillDto::from)
                .toList();
    }

    @Transactional
    public UserSkillDto addUserSkill(UUID userId, AddUserSkillRequest request) {
        SkillEntity skill = resolveOrCreateSkill(request);
        String proficiency = (request.proficiencyLevel() == null || request.proficiencyLevel().isBlank())
                ? "INTERMEDIATE"
                : request.proficiencyLevel().trim().toUpperCase(Locale.ROOT);

        UserSkillEntity existing = userSkillRepository.findByUserIdAndSkillId(userId, skill.getId())
                .orElse(null);
        if (existing != null) {
            existing.setProficiencyLevel(proficiency);
            return UserSkillDto.from(userSkillRepository.save(existing));
        }

        UserSkillEntity created = new UserSkillEntity(UUID.randomUUID(), userId, skill, proficiency);
        return UserSkillDto.from(userSkillRepository.save(created));
    }

    @Transactional
    public void removeUserSkill(UUID userId, UUID skillId) {
        userSkillRepository.deleteByUserIdAndSkillId(userId, skillId);
    }

    @Transactional(readOnly = true)
    public List<OpportunitySummaryDto> getSavedOpportunities(UUID userId) {
        return savedOpportunityRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(SavedOpportunityEntity::getOpportunity)
                .map(opportunityMapper::toSummary)
                .toList();
    }

    @Transactional
    public OpportunitySummaryDto saveOpportunity(UUID userId, UUID opportunityId) {
        OpportunityEntity opp = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found"));
        if (!savedOpportunityRepository.existsByUserIdAndOpportunityId(userId, opportunityId)) {
            savedOpportunityRepository.save(new SavedOpportunityEntity(UUID.randomUUID(), userId, opp));
        }
        return opportunityMapper.toSummary(opp);
    }

    @Transactional
    public void unsaveOpportunity(UUID userId, UUID opportunityId) {
        savedOpportunityRepository.deleteByUserIdAndOpportunityId(userId, opportunityId);
    }

    private SkillEntity resolveOrCreateSkill(AddUserSkillRequest request) {
        if (request.skillId() != null) {
            return skillRepository.findById(request.skillId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Skill not found"));
        }
        if (request.name() == null || request.name().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "skillId or name is required");
        }
        String trimmedName = request.name().trim();
        String slug = trimmedName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (slug.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "Invalid skill name");
        }
        String category = (request.category() == null || request.category().isBlank()) ? "General" : request.category().trim();
        return skillRepository.findBySlugIgnoreCase(slug)
                .orElseGet(() -> skillRepository.save(new SkillEntity(UUID.randomUUID(), trimmedName, slug, category)));
    }

    private UserEntity findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "User not found"));
    }

    private UserProfileDto toProfileDto(UserEntity user) {
        return new UserProfileDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getBio(),
                user.getAvatarUrl(),
                user.getLocation(),
                jsonSupport.readStringList(user.getInterestsJson()),
                jsonSupport.readMap(user.getPersonalInfoJson()),
                getUserSkills(user.getId()),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private UserPreferencesDto toPreferencesDto(UserPreferencesEntity prefs) {
        return new UserPreferencesDto(
                jsonSupport.readStringList(prefs.getPreferredModesJson()),
                jsonSupport.readStringList(prefs.getPreferredCategoriesJson()),
                jsonSupport.readStringList(prefs.getPreferredCountriesJson()),
                jsonSupport.readStringList(prefs.getPreferredOpportunityTypesJson()),
                prefs.getMinPrize(),
                prefs.getUpdatedAt()
        );
    }
}
