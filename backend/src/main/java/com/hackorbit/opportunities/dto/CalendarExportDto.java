package com.hackorbit.opportunities.dto;

import java.time.Instant;
import java.util.UUID;

public record CalendarExportDto(
        UUID opportunityId,
        String title,
        String filename,
        Instant startUtc,
        Instant endUtc,
        String location,
        String googleCalendarUrl,
        String icsContent
) {}
