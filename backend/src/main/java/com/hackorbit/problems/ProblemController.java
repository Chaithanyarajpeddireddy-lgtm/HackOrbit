package com.hackorbit.problems;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.opportunities.dto.ProblemStatementDto;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/problems")
public class ProblemController {

    private final ProblemStatementRepository problemRepository;

    public ProblemController(ProblemStatementRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProblemStatementDto>> getOne(@PathVariable UUID id) {
        ProblemStatementEntity p = problemRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Problem statement not found"));
        return ResponseEntity.ok(ApiResponse.ok(new ProblemStatementDto(
                p.getId(),
                p.getOpportunityId(),
                p.getTitle(),
                p.getOfficialDescription(),
                p.getNormalizedDescription(),
                p.getCategory(),
                p.getTrackName(),
                p.getSourceUrl(),
                p.getVerificationStatus(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        )));
    }
}
