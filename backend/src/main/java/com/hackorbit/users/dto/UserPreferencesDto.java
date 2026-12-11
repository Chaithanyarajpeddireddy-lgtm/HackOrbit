package com.hackorbit.users.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record UserPreferencesDto(
        List<String> preferredModes,
        List<String> preferredCategories,
        List<String> preferredCountries,
        List<String> preferredOpportunityTypes,
        BigDecimal minPrize,
        Instant updatedAt
) {}
