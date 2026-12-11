package com.hackorbit.opportunities.dto;

import java.util.List;
import java.util.Map;

public record GlobeResponseDto(
        List<GlobeMarkerDto> physicalEvents,
        List<GlobeMarkerDto> onlineEvents,
        List<GlobeMarkerDto> unlocatedEvents,
        int resultCount,
        Map<String, Object> filtersApplied
) {}
