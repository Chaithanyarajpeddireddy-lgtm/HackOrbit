package com.hackorbit;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
class Phase5ActivityCertificatesCommunityTest {

    private static final String DEMO_HACK_ID = "33333333-3333-3333-3333-333333333001";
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
    void registrationDocumentsWithdrawAndMyActivityWork() throws Exception {
        String userToken = registerAndGetToken("Chaithanya", "lead5@hackorbit.dev");
        String otherToken = registerAndGetToken("Other User", "other5@hackorbit.dev");

        // Apply to hackathon with initial document ref
        MvcResult applyRes = mockMvc.perform(post("/api/v1/opportunities/" + DEMO_HACK_ID + "/register")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamName":"NeuralNexus",
                                  "notes":"Building civic grievance triage",
                                  "documents":[
                                    {"documentType":"PROPOSAL","fileName":"proposal.pdf","fileUrl":"https://example.org/proposal.pdf","mimeType":"application/pdf"}
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.documents", hasSize(1)))
                .andReturn();

        String regId = objectMapper.readTree(applyRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Duplicate active registration rejected -> 409
        mockMvc.perform(post("/api/v1/opportunities/" + DEMO_HACK_ID + "/register")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isConflict());

        // Another user cannot attach doc or withdraw -> 403
        mockMvc.perform(post("/api/v1/registrations/" + regId + "/documents")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentType\":\"ID\",\"fileName\":\"id.png\"}"))
                .andExpect(status().isForbidden());

        // Owner attaches extra document
        mockMvc.perform(post("/api/v1/registrations/" + regId + "/documents")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documentType\":\"STUDENT_ID\",\"fileName\":\"student_id.pdf\",\"storageKey\":\"uploads/student.pdf\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.fileName").value("student_id.pdf"));

        // Register for competition
        mockMvc.perform(post("/api/v1/competitions/" + DEMO_COMP_ID + "/register")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teamName\":\"SoloML\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.opportunity.eventType").value("COMPETITION"));

        // My Applications (2) & Registered Hackathons (1)
        mockMvc.perform(get("/api/v1/users/me/applications")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/v1/users/me/registered-hackathons")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        // Withdraw hackathon registration
        mockMvc.perform(patch("/api/v1/registrations/" + regId + "/withdraw")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WITHDRAWN"));

        mockMvc.perform(get("/api/v1/users/me/registered-hackathons")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void certificatesStoreDownloadAndPublicVerificationWork() throws Exception {
        String userToken = registerAndGetToken("Rahim", "rahim5@hackorbit.dev");
        String otherToken = registerAndGetToken("Other", "otherc@hackorbit.dev");

        MvcResult createRes = mockMvc.perform(post("/api/v1/certificates")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "opportunityId":"33333333-3333-3333-3333-333333333001",
                                  "title":"Finalist — Civic AI Track",
                                  "issuer":"CivicTech Foundation India"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.certificateCode").isNotEmpty())
                .andReturn();

        JsonNode data = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("data");
        String certId = data.path("id").asText();
        String code = data.path("certificateCode").asText();

        // My Certificates
        mockMvc.perform(get("/api/v1/users/me/certificates")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        // Download authorized for owner, forbidden for other user
        mockMvc.perform(get("/api/v1/certificates/" + certId + "/download")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/certificates/" + certId + "/download").param("download", "true")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".html")))
                .andExpect(content().string(containsString(code)));

        // Public verification works without JWT
        mockMvc.perform(get("/api/v1/certificates/verify/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.valid").value(true))
                .andExpect(jsonPath("$.data.recipientName").value("Rahim"));
    }

    @Test
    void developerCommunityPostsCommentsAndReactionsWork() throws Exception {
        String userToken = registerAndGetToken("Sameer", "sameer5@hackorbit.dev");
        String otherToken = registerAndGetToken("Rahim", "rahimcomm@hackorbit.dev");

        // Create post
        MvcResult postRes = mockMvc.perform(post("/api/v1/community/posts")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "opportunityId":"33333333-3333-3333-3333-333333333001",
                                  "title":"Looking for Three.js teammate for DEMO-IN-001",
                                  "content":"We are building the Spring Boot backend and need a frontend lead.",
                                  "tags":["threejs","team-search"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.authorName").value("Sameer"))
                .andReturn();

        String postId = objectMapper.readTree(postRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Public list & detail work without auth
        mockMvc.perform(get("/api/v1/community/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        // Add comment & reaction
        mockMvc.perform(post("/api/v1/community/posts/" + postId + "/comments")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Count me in! Working on the Three.js globe now.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.authorName").value("Rahim"));

        mockMvc.perform(post("/api/v1/community/posts/" + postId + "/reactions")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reactionType\":\"UPVOTE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.UPVOTE").value(1));

        // Detail reflects comment + reaction
        mockMvc.perform(get("/api/v1/community/posts/" + postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.comments", hasSize(1)))
                .andExpect(jsonPath("$.data.reactionCounts.UPVOTE").value(1));

        // Non-owner cannot delete post -> 403; owner can -> 200
        mockMvc.perform(delete("/api/v1/community/posts/" + postId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/community/posts/" + postId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());
    }
}
