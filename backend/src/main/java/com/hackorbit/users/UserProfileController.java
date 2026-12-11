package com.hackorbit.users;

import com.hackorbit.auth.JwtService.AuthenticatedPrincipal;
import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.opportunities.dto.OpportunitySummaryDto;
import com.hackorbit.skills.AddUserSkillRequest;
import com.hackorbit.skills.UserSkillDto;
import com.hackorbit.users.dto.UpdatePreferencesRequest;
import com.hackorbit.users.dto.UpdateProfileRequest;
import com.hackorbit.users.dto.UserPreferencesDto;
import com.hackorbit.users.dto.UserProfileDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserProfileController {

    private final UserProfileService profileService;

    public UserProfileController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileDto>> getMe(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(principal.userId())));
    }

    @PatchMapping
    public ResponseEntity<ApiResponse<UserProfileDto>> updateMe(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", profileService.updateProfile(principal.userId(), request)));
    }

    @GetMapping("/preferences")
    public ResponseEntity<ApiResponse<UserPreferencesDto>> getPreferences(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getPreferences(principal.userId())));
    }

    @PatchMapping("/preferences")
    public ResponseEntity<ApiResponse<UserPreferencesDto>> updatePreferences(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody UpdatePreferencesRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Preferences updated",
                profileService.updatePreferences(principal.userId(), request)));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<UserSkillDto>>> getSkills(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getUserSkills(principal.userId())));
    }

    @PostMapping("/skills")
    public ResponseEntity<ApiResponse<UserSkillDto>> addSkill(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody AddUserSkillRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Skill added", profileService.addUserSkill(principal.userId(), request)));
    }

    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<ApiResponse<Void>> removeSkill(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID skillId
    ) {
        profileService.removeUserSkill(principal.userId(), skillId);
        return ResponseEntity.ok(ApiResponse.ok("Skill removed", null));
    }

    @GetMapping("/saved-hackathons")
    public ResponseEntity<ApiResponse<List<OpportunitySummaryDto>>> getSaved(
            @AuthenticationPrincipal AuthenticatedPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getSavedOpportunities(principal.userId())));
    }

    @PostMapping("/saved-hackathons/{hackathonId}")
    public ResponseEntity<ApiResponse<OpportunitySummaryDto>> save(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID hackathonId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Saved", profileService.saveOpportunity(principal.userId(), hackathonId)));
    }

    @DeleteMapping("/saved-hackathons/{hackathonId}")
    public ResponseEntity<ApiResponse<Void>> unsave(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @PathVariable UUID hackathonId
    ) {
        profileService.unsaveOpportunity(principal.userId(), hackathonId);
        return ResponseEntity.ok(ApiResponse.ok("Removed from saved", null));
    }
}
