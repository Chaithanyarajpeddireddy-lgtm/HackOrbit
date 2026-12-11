package com.hackorbit.opportunities.service;

import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.opportunities.dto.OpportunityMatchDto;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.opportunities.model.OpportunityType;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.skills.UserSkillEntity;
import com.hackorbit.skills.UserSkillRepository;
import com.hackorbit.users.UserEntity;
import com.hackorbit.users.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpportunityMatchService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final OpportunityRepository opportunityRepository;
    private final OpportunityMapper mapper;
    private final JsonSupport jsonSupport;

    public OpportunityMatchService(
            UserRepository userRepository,
            UserSkillRepository userSkillRepository,
            OpportunityRepository opportunityRepository,
            OpportunityMapper mapper,
            JsonSupport jsonSupport
    ) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.opportunityRepository = opportunityRepository;
        this.mapper = mapper;
        this.jsonSupport = jsonSupport;
    }

    @Transactional(readOnly = true)
    public List<OpportunityMatchDto> matchHackathonsForUser(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "User not found"));

        Set<String> userSkillSlugs = userSkillRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(UserSkillEntity::getSkill)
                .map(s -> s.getSlug().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        Set<String> interests = jsonSupport.readStringList(user.getInterestsJson()).stream()
                .map(s -> s.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        String userLocation = user.getLocation() == null ? "" : user.getLocation().trim().toLowerCase(Locale.ROOT);

        List<OpportunityEntity> hackathons = opportunityRepository
                .findByOpportunityTypeOrderByRegistrationDeadlineAsc(OpportunityType.HACKATHON);

        return hackathons.stream()
                .map(opp -> score(opp, userSkillSlugs, interests, userLocation))
                .sorted(Comparator.comparingInt(OpportunityMatchDto::matchScore).reversed())
                .toList();
    }

    private OpportunityMatchDto score(
            OpportunityEntity opp,
            Set<String> userSkillSlugs,
            Set<String> interests,
            String userLocation
    ) {
        int score = 20; // base relevance for active hackathons
        List<String> reasons = new ArrayList<>();

        List<String> reqSkills = jsonSupport.readStringList(opp.getRequiredSkillsJson());
        List<String> matchedSkills = reqSkills.stream()
                .filter(s -> userSkillSlugs.contains(s.toLowerCase(Locale.ROOT)))
                .toList();
        if (!matchedSkills.isEmpty()) {
            score += Math.min(50, matchedSkills.size() * 20);
            reasons.add("Matched skills: " + String.join(", ", matchedSkills));
        }

        String categoryLower = opp.getCategory() == null ? "" : opp.getCategory().toLowerCase(Locale.ROOT);
        if (!categoryLower.isBlank() && interests.stream().anyMatch(i -> i.contains(categoryLower) || categoryLower.contains(i))) {
            score += 15;
            reasons.add("Matches interest: " + opp.getCategory());
        }

        if (!userLocation.isBlank()) {
            String country = opp.getCountryName() == null ? "" : opp.getCountryName().toLowerCase(Locale.ROOT);
            String city = opp.getCity() == null ? "" : opp.getCity().toLowerCase(Locale.ROOT);
            if ((!country.isBlank() && userLocation.contains(country))
                    || (!city.isBlank() && userLocation.contains(city))) {
                score += 15;
                reasons.add("Matches your location");
            }
        } else if ("ONLINE".equals(opp.getParticipationMode().name())) {
            score += 10;
            reasons.add("Open globally online");
        }

        if (opp.getEligibilityJson() != null && opp.getEligibilityJson().toLowerCase(Locale.ROOT).contains("student")) {
            reasons.add("Eligibility metadata available");
        }

        return new OpportunityMatchDto(mapper.toSummary(opp), Math.min(100, score), reasons);
    }
}
