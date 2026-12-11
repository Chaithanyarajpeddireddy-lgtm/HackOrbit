package com.hackorbit.roadmaps;

import com.hackorbit.ai.AiPayloads.GeneratedRoadmapPayload;
import com.hackorbit.ai.AiPayloads.GeneratedStagePayload;
import com.hackorbit.ai.AiPayloads.RoadmapInputsDto;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RoadmapValidator {

    private static final List<String> EXPECTED_CODES = List.of(
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
            "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"
    );

    private static final Set<String> VALID_ENDPOINT_PREFIXES = Set.of(
            "/api/v1/health",
            "/api/v1/auth/",
            "/api/v1/opportunities",
            "/api/v1/hackathons",
            "/api/v1/conferences",
            "/api/v1/competitions",
            "/api/v1/explore/",
            "/api/v1/users/me",
            "/api/v1/skills",
            "/api/v1/sources",
            "/api/v1/registrations/",
            "/api/v1/certificates",
            "/api/v1/community/posts",
            "/api/v1/organizations/",
            "/api/v1/people/",
            "/api/v1/problems/",
            "/api/v1/research/",
            "/api/v1/roadmaps/",
            "/api/v1/project-lab/",
            "/api/v1/notifications",
            "/api/v1/admin/"
    );

    public ValidationSummary validate(GeneratedRoadmapPayload payload, RoadmapInputsDto inputs) {
        if (payload == null || payload.stages() == null || payload.stages().size() != 26) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                    "Roadmap must contain exactly 26 ordered stages A–Z");
        }

        Map<String, GeneratedStagePayload> byCode = new HashMap<>();
        int totalMinutes = 0;

        for (int i = 0; i < 26; i++) {
            GeneratedStagePayload stage = payload.stages().get(i);
            String expectedCode = EXPECTED_CODES.get(i);
            if (!expectedCode.equals(stage.code()) || stage.order() != i + 1) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                        "Stage order mismatch at index " + i + ": expected " + expectedCode);
            }
            if (isBlank(stage.title()) || isBlank(stage.objective())) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                        "Stage " + stage.code() + " must include title and objective");
            }
            if (!stage.applicable() && isBlank(stage.notApplicableReason())) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                        "Stage " + stage.code() + " is NOT_APPLICABLE without a reason");
            }
            if (stage.applicable()) {
                if (stage.instructions() == null || stage.instructions().isEmpty()
                        || stage.deliverables() == null || stage.deliverables().isEmpty()
                        || stage.acceptanceCriteria() == null || stage.acceptanceCriteria().isEmpty()) {
                    throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                            "Stage " + stage.code() + " missing instructions, deliverables, or acceptance criteria");
                }
            }
            validateEndpointRefs(stage.code(), stage.endpointRefs());
            totalMinutes += Math.max(0, stage.estimatedMinutes());
            byCode.put(stage.code(), stage);
        }

        ensureAcyclicDependencies(byCode);

        int availableMinutes = Math.max(60, inputs.availableHours() * 60);
        boolean fitsBudget = totalMinutes <= availableMinutes;
        return new ValidationSummary(totalMinutes, availableMinutes, fitsBudget);
    }

    private void validateEndpointRefs(String stageCode, List<String> refs) {
        if (refs == null) {
            return;
        }
        for (String ref : refs) {
            String pathOnly = stripMethod(ref);
            boolean valid = VALID_ENDPOINT_PREFIXES.stream().anyMatch(pathOnly::startsWith);
            if (!valid) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                        "Stage " + stageCode + " references unknown endpoint: " + ref);
            }
        }
    }

    private String stripMethod(String ref) {
        if (ref == null) {
            return "";
        }
        String trimmed = ref.trim();
        int idx = trimmed.indexOf("/api/v1/");
        return idx >= 0 ? trimmed.substring(idx) : trimmed;
    }

    private void ensureAcyclicDependencies(Map<String, GeneratedStagePayload> byCode) {
        Map<String, Integer> visitState = new HashMap<>(); // 0=unvisited, 1=visiting, 2=done
        for (String code : EXPECTED_CODES) {
            if (visitState.getOrDefault(code, 0) == 0) {
                dfs(code, byCode, visitState, new HashSet<>());
            }
        }
    }

    private void dfs(
            String code,
            Map<String, GeneratedStagePayload> byCode,
            Map<String, Integer> state,
            Set<String> path
    ) {
        state.put(code, 1);
        path.add(code);
        GeneratedStagePayload stage = byCode.get(code);
        if (stage != null && stage.dependencyCodes() != null) {
            for (String dep : stage.dependencyCodes()) {
                if (!byCode.containsKey(dep)) {
                    throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                            "Stage " + code + " depends on unknown stage: " + dep);
                }
                if (state.getOrDefault(dep, 0) == 1) {
                    throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorCode.VALIDATION_ERROR,
                            "Circular dependency detected involving stage " + code + " -> " + dep);
                }
                if (state.getOrDefault(dep, 0) == 0) {
                    dfs(dep, byCode, state, path);
                }
            }
        }
        path.remove(code);
        state.put(code, 2);
    }

    private static boolean isBlank(String val) {
        return val == null || val.isBlank();
    }

    public record ValidationSummary(int estimatedTotalMinutes, int availableMinutes, boolean fitsBudget) {}
}
