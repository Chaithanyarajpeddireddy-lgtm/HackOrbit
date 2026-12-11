package com.hackorbit;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackorbit.users.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
class Phase2OpportunityAndProfileIntegrationTest {

    private static final String DEMO_IN_ID = "33333333-3333-3333-3333-333333333001";
    private static final String DEMO_CONF_ID = "33333333-3333-3333-3333-333333333005";
    private static final String DEMO_COMP_ID = "33333333-3333-3333-3333-333333333006";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        userRepository.deleteAll();
    }

    @Test
    void opportunitiesConferencesCompetitionsAndFiltersWork() throws Exception {
        // Shared /opportunities returns all 6 seeded items
        mockMvc.perform(get("/api/v1/opportunities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalElements").value(6));

        // /hackathons returns only HACKATHON type (4 seeded)
        mockMvc.perform(get("/api/v1/hackathons").param("country", "IN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.items[*].eventType", hasItem("HACKATHON")));

        // /conferences returns CONFERENCE type
        mockMvc.perform(get("/api/v1/conferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(DEMO_CONF_ID));

        mockMvc.perform(get("/api/v1/conferences/" + DEMO_CONF_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.eventType").value("CONFERENCE"));

        // /competitions returns COMPETITION type
        mockMvc.perform(get("/api/v1/competitions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(DEMO_COMP_ID));

        // Cross-type detail guard: asking /hackathons/{confId} returns 404
        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_CONF_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    @Test
    void globeSeparatesVerifiedPhysicalOnlineAndUnlocatedEvents() throws Exception {
        mockMvc.perform(get("/api/v1/explore/globe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.resultCount").value(6))
                .andExpect(jsonPath("$.data.physicalEvents", hasSize(3)))
                .andExpect(jsonPath("$.data.onlineEvents", hasSize(2)))
                .andExpect(jsonPath("$.data.unlocatedEvents", hasSize(1)))
                .andExpect(jsonPath("$.data.physicalEvents[0].latitude").value(16.5062))
                .andExpect(jsonPath("$.data.physicalEvents[0].longitude").value(80.648))
                .andExpect(jsonPath("$.data.onlineEvents[0].latitude").doesNotExist())
                .andExpect(jsonPath("$.data.unlocatedEvents[0].latitude").doesNotExist());

        mockMvc.perform(get("/api/v1/explore/globe").param("eventType", "HACKATHON").param("country", "IN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.physicalEvents", hasSize(1)))
                .andExpect(jsonPath("$.data.unlocatedEvents", hasSize(1)));

        mockMvc.perform(get("/api/v1/explore/filters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.opportunityTypes", hasItem("CONFERENCE")))
                .andExpect(jsonPath("$.data.countries[*].code", hasItem("IN")));
    }

    @Test
    void hackathonSubResourcesAndCalendarExportWork() throws Exception {
        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_IN_ID + "/sources"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].externalEventId").value("DEMO-IN-001"));

        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_IN_ID + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].fieldName").value("registration_deadline"));

        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_IN_ID + "/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_IN_ID + "/people"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_IN_ID + "/problems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].verificationStatus").value("VERIFIED_OFFICIAL"));

        mockMvc.perform(get("/api/v1/opportunities/" + DEMO_IN_ID + "/calendar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.icsContent", containsString("BEGIN:VCALENDAR")))
                .andExpect(jsonPath("$.data.googleCalendarUrl", containsString("calendar.google.com")));

        mockMvc.perform(get("/api/v1/opportunities/" + DEMO_IN_ID + "/calendar").param("download", "true"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".ics")))
                .andExpect(content().string(containsString("BEGIN:VEVENT")));
    }

    @Test
    void profileSkillsPreferencesSavedAndHackathonMatchingWork() throws Exception {
        MvcResult reg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Rahimullah","email":"rahim@hackorbit.dev","password":"strong-password-123"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(reg.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // Catalog skills
        mockMvc.perform(get("/api/v1/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(8))));

        // Update personal info, bio, avatar, location, interests
        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio":"Full-stack React & Java builder",
                                  "avatarUrl":"https://example.org/avatar.png",
                                  "location":"Vijayawada, India",
                                  "interests":["AI","FinTech"],
                                  "personalInfo":{"college":"KL University","graduationYear":2027}
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bio").value("Full-stack React & Java builder"))
                .andExpect(jsonPath("$.data.location").value("Vijayawada, India"))
                .andExpect(jsonPath("$.data.interests", hasItem("AI")))
                .andExpect(content().string(not(containsString("passwordHash"))));

        // Attach Spring Boot skill
        mockMvc.perform(post("/api/v1/users/me/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"skillId":"11111111-1111-1111-1111-111111111002","proficiencyLevel":"ADVANCED"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.slug").value("spring-boot"));

        // Also add custom skill by name
        mockMvc.perform(post("/api/v1/users/me/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Docker","category":"DevOps","proficiencyLevel":"INTERMEDIATE"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.slug").value("docker"));

        // Matches endpoint ranks DEMO-IN-001 at top due to spring-boot + AI + India location
        mockMvc.perform(get("/api/v1/hackathons/matches")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].opportunity.id").value(DEMO_IN_ID))
                .andExpect(jsonPath("$.data[0].matchScore", greaterThanOrEqualTo(60)));

        // Save and unsave hackathon
        mockMvc.perform(post("/api/v1/users/me/saved-hackathons/" + DEMO_IN_ID)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/users/me/saved-hackathons")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        mockMvc.perform(delete("/api/v1/users/me/saved-hackathons/" + DEMO_IN_ID)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
