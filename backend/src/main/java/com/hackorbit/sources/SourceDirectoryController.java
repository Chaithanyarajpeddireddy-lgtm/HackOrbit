package com.hackorbit.sources;

import com.hackorbit.common.api.ApiResponse;
import com.hackorbit.opportunities.repository.SourceRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sources")
public class SourceDirectoryController {

    private final SourceRepository sourceRepository;

    public SourceDirectoryController(SourceRepository sourceRepository) {
        this.sourceRepository = sourceRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PublicSourceDto>>> listEnabled() {
        List<PublicSourceDto> list = sourceRepository.findByEnabledTrueOrderByNameAsc().stream()
                .map(s -> new PublicSourceDto(
                        s.getId(),
                        s.getName(),
                        s.getBaseUrl(),
                        s.getSourceType(),
                        s.getAccessMethod(),
                        s.getHealthStatus(),
                        s.getLastSuccessAt()
                ))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    public record PublicSourceDto(
            UUID id,
            String name,
            String baseUrl,
            String sourceType,
            String accessMethod,
            String healthStatus,
            Instant lastSuccessAt
    ) {}
}
