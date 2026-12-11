package com.hackorbit.opportunities.service;

import com.hackorbit.opportunities.dto.CalendarExportDto;
import com.hackorbit.opportunities.model.OpportunityEntity;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CalendarExportService {

    private static final DateTimeFormatter ICS_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private final OpportunityQueryService queryService;

    public CalendarExportService(OpportunityQueryService queryService) {
        this.queryService = queryService;
    }

    public CalendarExportDto buildExport(UUID opportunityId) {
        OpportunityEntity opp = queryService.findEntityOrThrow(opportunityId, null);
        Instant start = opp.getEventStart() != null
                ? opp.getEventStart()
                : (opp.getRegistrationDeadline() != null ? opp.getRegistrationDeadline() : Instant.now().truncatedTo(ChronoUnit.SECONDS));
        Instant end = opp.getEventEnd() != null && opp.getEventEnd().isAfter(start)
                ? opp.getEventEnd()
                : start.plus(2, ChronoUnit.HOURS);

        String location = buildLocation(opp);
        String startStr = ICS_FORMAT.format(start);
        String endStr = ICS_FORMAT.format(end);
        String stamp = ICS_FORMAT.format(Instant.now());

        String ics = String.join("\r\n",
                "BEGIN:VCALENDAR",
                "VERSION:2.0",
                "PRODID:-//HackOrbit//Opportunity Calendar//EN",
                "BEGIN:VEVENT",
                "UID:" + opp.getId() + "@hackorbit.app",
                "DTSTAMP:" + stamp,
                "DTSTART:" + startStr,
                "DTEND:" + endStr,
                "SUMMARY:" + escapeIcs(opp.getTitle()),
                "DESCRIPTION:" + escapeIcs(opp.getDescription() + " Official URL: " + opp.getOfficialUrl()),
                "LOCATION:" + escapeIcs(location),
                "URL:" + opp.getOfficialUrl(),
                "END:VEVENT",
                "END:VCALENDAR"
        );

        String googleUrl = "https://calendar.google.com/calendar/render?action=TEMPLATE"
                + "&text=" + encode(opp.getTitle())
                + "&dates=" + startStr + "/" + endStr
                + "&details=" + encode(opp.getDescription() + "\nOfficial URL: " + opp.getOfficialUrl())
                + "&location=" + encode(location);

        String filename = "hackorbit-" + opp.getId() + ".ics";
        return new CalendarExportDto(opp.getId(), opp.getTitle(), filename, start, end, location, googleUrl, ics);
    }

    private String buildLocation(OpportunityEntity opp) {
        if (opp.getCity() != null && opp.getCountryName() != null) {
            return opp.getVenue() != null
                    ? opp.getVenue() + ", " + opp.getCity() + ", " + opp.getCountryName()
                    : opp.getCity() + ", " + opp.getCountryName();
        }
        return opp.getParticipationMode().name();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    private static String escapeIcs(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace(",", "\\,")
                .replace(";", "\\;")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n");
    }
}
