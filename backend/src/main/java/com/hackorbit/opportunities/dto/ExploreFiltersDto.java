package com.hackorbit.opportunities.dto;

import java.util.List;

public record ExploreFiltersDto(
        List<CountryOption> countries,
        List<String> categories,
        List<String> opportunityTypes,
        List<String> modes,
        List<String> registrationStatuses,
        List<String> eventStatuses
) {
    public record CountryOption(String code, String name) {}
}
