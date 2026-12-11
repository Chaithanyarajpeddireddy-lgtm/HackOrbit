package com.hackorbit.users.dto;

import java.math.BigDecimal;
import java.util.List;

public record UpdatePreferencesRequest(
        List<String> preferredModes,
        List<String> preferredCategories,
        List<String> preferredCountries,
        List<String> preferredOpportunityTypes,
        BigDecimal minPrize
) {}
