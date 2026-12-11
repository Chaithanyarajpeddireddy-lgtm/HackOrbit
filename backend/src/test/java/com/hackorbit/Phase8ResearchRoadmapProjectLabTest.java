package com.hackorbit;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackorbit.ai.AiPayloads.GeneratedRoadmapPayload;
import com.hackorbit.ai.AiPayloads.GeneratedStagePayload;
import com.hackorbit.ai.AiPayloads.RoadmapInputsDto;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.roadmaps.RoadmapValidator;
import com.hackorbit.users.UserRepository;
import java.util.List;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
class Phase8ResearchRoadmapProjectLabTest {

    private static final String DEMO_HACK_ID = "33333333-3333-3333-3333-333333333001";
    private static final String DEMO_PROBLEM_ID = "99999999-9999-9999-9999-999999999001";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoadmapValidator roadmapValidator;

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

    private String registerAndGetToken(String name, String email) throws Exception {
        MvcResult reg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"strong-password-123\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(reg.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    void eventResearchProblemAnalysisAndPaperDiscoveryWork() throws Exception {
        String token = registerAndGetToken("Chaithanya", "lead8@hackorbit.dev");

        // Trigger async event research (202 Accepted)
        MvcResult res = mockMvc.perform(post("/api/v1/hackathons/" + DEMO_HACK_ID + "/research")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.status").value("QUEUED"))
                .andExpect(jsonPath("$.data.reportId").isNotEmpty())
                .andReturn();

        JsonNode data = objectMapper.readTree(res.getResponse().getContentAsString()).path("data");
        String jobId = data.path("jobId").asText();
        String reportId = data.path("reportId").asText();

        // Job status is authenticated and completed (sync executor in test profile)
        mockMvc.perform(get("/api/v1/research/jobs/" + jobId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        // Report contains claims separated into OFFICIAL_FACT & AI_RECOMMENDATION + sources
        mockMvc.perform(get("/api/v1/research/" + reportId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.sources", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data.claims[*].informationClass", hasItem("OFFICIAL_FACT")))
                .andExpect(jsonPath("$.data.claims[*].informationClass", hasItem("AI_RECOMMENDATION")));

        // Combined intelligence
        mockMvc.perform(get("/api/v1/hackathons/" + DEMO_HACK_ID + "/intelligence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.latestReport.id").value(reportId));

        // Problem analysis preserves verbatim official wording
        mockMvc.perform(post("/api/v1/problems/" + DEMO_PROBLEM_ID + "/analyze")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/api/v1/problems/" + DEMO_PROBLEM_ID + "/analysis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.officialDescription", containsString("multilingual civic grievance triage")))
                .andExpect(jsonPath("$.data.analysis.officialRequirements", hasSize(greaterThan(0))));

        // Paper discovery
        mockMvc.perform(post("/api/v1/problems/" + DEMO_PROBLEM_ID + "/papers/discover")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/api/v1/problems/" + DEMO_PROBLEM_ID + "/papers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data[0].paperUrl", containsString("https://")));
    }

    @Test
    void azRoadmapGenerationAndProjectLabExecutionFlowWork() throws Exception {
        String token = registerAndGetToken("Chaithanya", "lab8@hackorbit.dev");
        String otherToken = registerAndGetToken("Other User", "other8@hackorbit.dev");

        // Generate 26-stage A-Z roadmap (202 Accepted)
        MvcResult rmRes = mockMvc.perform(post("/api/v1/problems/" + DEMO_PROBLEM_ID + "/roadmaps")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamSize":3,
                                  "availableHours":24,
                                  "skillLevel":"INTERMEDIATE",
                                  "preferredStack":["Java","Spring Boot","React","PostgreSQL"],
                                  "constraints":["Must have a working demo"],
                                  "includeCodeGuidance":true
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.roadmapId").isNotEmpty())
                .andReturn();

        String roadmapId = objectMapper.readTree(rmRes.getResponse().getContentAsString())
                .path("data").path("roadmapId").asText();

        // Owner retrieves all 26 stages A..Z; other user gets 403
        mockMvc.perform(get("/api/v1/roadmaps/" + roadmapId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/roadmaps/" + roadmapId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("READY"))
                .andExpect(jsonPath("$.data.stages", hasSize(26)))
                .andExpect(jsonPath("$.data.stages[0].code").value("A"))
                .andExpect(jsonPath("$.data.stages[25].code").value("Z"));

        // Create AI Project Lab session
        MvcResult sessRes = mockMvc.perform(post("/api/v1/project-lab/sessions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roadmapId\":\"" + roadmapId + "\",\"title\":\"NeuralNexus Civic MVP\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String sessionId = objectMapper.readTree(sessRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Fetch tasks & mark first task DONE
        MvcResult tasksRes = mockMvc.perform(get("/api/v1/project-lab/sessions/" + sessionId + "/tasks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(20))))
                .andReturn();
        String firstTaskId = objectMapper.readTree(tasksRes.getResponse().getContentAsString())
                .path("data").get(0).path("id").asText();

        mockMvc.perform(patch("/api/v1/project-lab/sessions/" + sessionId + "/tasks/" + firstTaskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\",\"notes\":\"Challenge parsed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DONE"));

        // Session detail reflects updated progress
        mockMvc.perform(get("/api/v1/project-lab/sessions/" + sessionId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.progress.doneTasks").value(1));

        // Contextual AI mentor returns guidance + exact /api/v1/auth/login ref
        mockMvc.perform(post("/api/v1/project-lab/sessions/" + sessionId + "/chat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Explain Spring Boot authentication implementation\",\"currentStageCode\":\"Q\",\"taskId\":\"" + firstTaskId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.endpointRefs", hasItem("POST /api/v1/auth/login")));
    }

    @Test
    void roadmapValidatorRejectsIncompleteStages() {
        GeneratedRoadmapPayload invalid = new GeneratedRoadmapPayload("Broken", List.of(
                new GeneratedStagePayload("A", "Only One", 1, true, null, "Obj", List.of(),
                        List.of("step"), List.of("del"), List.of("ac"), 30, List.of(), List.of(), List.of(), List.of(), List.of())
        ));
        RoadmapInputsDto inputs = new RoadmapInputsDto(2, 24, "INTERMEDIATE", List.of(), List.of(), true);
        assertThrows(ApiException.class, () -> roadmapValidator.validate(invalid, inputs));
    }
}
