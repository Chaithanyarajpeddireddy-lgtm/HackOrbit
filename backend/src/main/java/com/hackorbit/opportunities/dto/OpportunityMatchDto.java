package com.hackorbit.opportunities.dto;

import java.util.List;

public record OpportunityMatchDto(
        OpportunitySummaryDto opportunity,
        int matchScore,
        List<String> matchedReasons
) {}
