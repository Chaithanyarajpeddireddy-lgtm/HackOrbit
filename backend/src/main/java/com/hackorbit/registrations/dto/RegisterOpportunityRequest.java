package com.hackorbit.registrations.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RegisterOpportunityRequest(
        @Size(max = 160) String teamName,
        @Size(max = 2000) String notes,
        @Valid List<DocumentInputDto> documents
) {}
