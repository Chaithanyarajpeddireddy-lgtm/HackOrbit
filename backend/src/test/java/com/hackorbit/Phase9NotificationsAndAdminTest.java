package com.hackorbit;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackorbit.admin.DuplicateReviewItemEntity;
import com.hackorbit.admin.DuplicateReviewRepository;
import com.hackorbit.users.UserEntity;
import com.hackorbit.users.UserRepository;
import com.hackorbit.users.UserRole;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
class Phase9NotificationsAndAdminTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DuplicateReviewRepository duplicateReviewRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void notificationsPreferencesAndRegistrationAlertWorkflow() throws Exception {
        String applicantEmail = "notify-user-" + UUID.randomUUID() + "@hackorbit.dev";
        JsonNode applicantAuth = registerAndExtractData("Notify Applicant", applicantEmail);
        String applicantToken = applicantAuth.get("accessToken").asText();

        String otherEmail = "other-user-" + UUID.randomUUID() + "@hackorbit.dev";
        String otherToken = registerAndExtractData("Other User", otherEmail).get("accessToken").asText();

        String adminToken = createAdminAndLogin();

        String oppId = "33333333-3333-3333-3333-333333333001";

        // Save opportunity so admin update can notify bookmarked users
        mockMvc.perform(post("/api/v1/users/me/saved-hackathons/" + oppId)
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isCreated());

        // Apply to opportunity
        MvcResult regResult = mockMvc.perform(post("/api/v1/opportunities/" + oppId + "/register")
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teamName\":\"OrbitNotify\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String regId = objectMapper.readTree(regResult.getResponse().getContentAsString())
                .get("data").get("id").asText();

        // Admin approves application -> sends APPLICATION_STATUS notification
        mockMvc.perform(patch("/api/v1/admin/registrations/" + regId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // Admin updates opportunity deadline -> sends DEADLINE_ALERT notification to saved user
        mockMvc.perform(patch("/api/v1/admin/opportunities/" + oppId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"registrationDeadline\":\"2027-01-02T18:29:00Z\"}"))
                .andExpect(status().isOk());

        // Unread count should be >= 2
        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount", greaterThanOrEqualTo(2)));

        MvcResult listResult = mockMvc.perform(get("/api/v1/notifications?unreadOnly=true")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()", greaterThanOrEqualTo(2)))
                .andReturn();
        String firstNotifId = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .get("data").get("items").get(0).get("id").asText();

        // Other user cannot mark applicant's notification read
        mockMvc.perform(patch("/api/v1/notifications/" + firstNotifId + "/read")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        // Owner marks one notification read, then marks all read
        mockMvc.perform(patch("/api/v1/notifications/" + firstNotifId + "/read")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.read").value(true));

        mockMvc.perform(patch("/api/v1/notifications/read-all")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.markedRead", greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(0));

        // Notification preferences default + patch suppressing application alerts
        mockMvc.perform(get("/api/v1/notifications/preferences")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inAppEnabled").value(true))
                .andExpect(jsonPath("$.data.applicationAlerts").value(true));

        mockMvc.perform(patch("/api/v1/notifications/preferences")
                        .header("Authorization", "Bearer " + applicantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"applicationAlerts\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.applicationAlerts").value(false));

        // Another admin status change should not create unread notification now
        mockMvc.perform(patch("/api/v1/admin/registrations/" + regId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDING\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(0));
    }

    @Test
    void adminUsersOpportunitiesSourcesDiscoveryAndReviewQueue() throws Exception {
        String userEmail = "member-" + UUID.randomUUID() + "@hackorbit.dev";
        JsonNode userAuth = registerAndExtractData("Regular Member", userEmail);
        String userToken = userAuth.get("accessToken").asText();
        String userRefresh = userAuth.get("refreshToken").asText();
        String userId = userAuth.get("user").get("id").asText();

        // Public source directory stays accessible, while admin endpoints reject regular USER
        mockMvc.perform(get("/api/v1/sources"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/sources")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Blocked\",\"baseUrl\":\"https://example.org\",\"sourceType\":\"API\",\"accessMethod\":\"REST\"}"))
                .andExpect(status().isForbidden());

        String adminToken = createAdminAndLogin();

        // Admin disables user -> blocks login and refresh
        mockMvc.perform(get("/api/v1/admin/users?q=" + userEmail)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].id").value(userId));

        mockMvc.perform(patch("/api/v1/admin/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + userEmail + "\",\"password\":\"strong-password-123\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + userRefresh + "\"}"))
                .andExpect(status().isForbidden());

        // Admin Opportunity CRUD
        MvcResult createOppRes = mockMvc.perform(post("/api/v1/admin/opportunities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "opportunityType": "CONFERENCE",
                                  "title": "Admin Curated Distributed Systems Summit",
                                  "description": "Backend engineering summit created via admin API.",
                                  "category": "Cloud",
                                  "officialUrl": "https://example.org/admin-summit",
                                  "eventStatus": "UPCOMING",
                                  "registrationStatus": "OPEN",
                                  "participationMode": "IN_PERSON",
                                  "countryCode": "IN",
                                  "countryName": "India",
                                  "city": "Hyderabad"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.eventType").value("CONFERENCE"))
                .andReturn();
        String createdOppId = objectMapper.readTree(createOppRes.getResponse().getContentAsString())
                .get("data").get("id").asText();

        mockMvc.perform(get("/api/v1/admin/opportunities?type=CONFERENCE")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", greaterThanOrEqualTo(1)));

        mockMvc.perform(delete("/api/v1/admin/opportunities/" + createdOppId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // Admin Source CRUD + health + discovery jobs + retry
        MvcResult sourceRes = mockMvc.perform(post("/api/v1/sources")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Devpost Official RSS",
                                  "baseUrl": "https://devpost.com/hackathons",
                                  "sourceType": "RSS",
                                  "accessMethod": "PUBLIC_FEED"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String sourceId = objectMapper.readTree(sourceRes.getResponse().getContentAsString())
                .get("data").get("id").asText();

        mockMvc.perform(patch("/api/v1/sources/" + sourceId + "/enabled")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));

        MvcResult failedJobRes = mockMvc.perform(post("/api/v1/admin/discovery/run")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceId\":\"" + sourceId + "\",\"jobType\":\"INCREMENTAL\",\"idempotencyKey\":\"idem-" + sourceId + "\",\"simulateFailure\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FAILED"))
                .andReturn();
        String jobId = objectMapper.readTree(failedJobRes.getResponse().getContentAsString())
                .get("data").get("id").asText();

        // Idempotent replay returns same job
        mockMvc.perform(post("/api/v1/admin/discovery/run")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceId\":\"" + sourceId + "\",\"jobType\":\"INCREMENTAL\",\"idempotencyKey\":\"idem-" + sourceId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(jobId));

        mockMvc.perform(post("/api/v1/admin/discovery/jobs/" + jobId + "/retry")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.data.retryCount").value(1));

        mockMvc.perform(get("/api/v1/sources/" + sourceId + "/health")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalJobsForSource").value(1))
                .andExpect(jsonPath("$.data.healthStatus").value("HEALTHY"));

        mockMvc.perform(get("/api/v1/admin/discovery/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.succeededJobs", greaterThanOrEqualTo(1)));

        // Duplicate review queue approve/reject
        DuplicateReviewItemEntity approveItem = duplicateReviewRepository.save(new DuplicateReviewItemEntity(
                UUID.randomUUID(),
                UUID.fromString(sourceId),
                "Duplicate Candidate Hack " + UUID.randomUUID().toString().substring(0, 6),
                "https://example.org/dup-candidate",
                "{}",
                null,
                0.78,
                "PENDING"
        ));
        DuplicateReviewItemEntity rejectItem = duplicateReviewRepository.save(new DuplicateReviewItemEntity(
                UUID.randomUUID(),
                UUID.fromString(sourceId),
                "Rejected Candidate Hack",
                "https://example.org/dup-reject",
                "{}",
                null,
                0.95,
                "PENDING"
        ));

        mockMvc.perform(get("/api/v1/admin/review-queue?status=PENDING")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", greaterThanOrEqualTo(2)));

        mockMvc.perform(post("/api/v1/admin/review-queue/" + approveItem.getId() + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(post("/api/v1/admin/review-queue/" + rejectItem.getId() + "/reject")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"));

        // Dashboard + Research jobs monitor
        mockMvc.perform(get("/api/v1/admin/research/jobs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recentAuditLogs.length()", greaterThanOrEqualTo(1)));
    }

    private JsonNode registerAndExtractData(String name, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"strong-password-123\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    private String createAdminAndLogin() throws Exception {
        String adminEmail = "admin-" + UUID.randomUUID() + "@hackorbit.dev";
        userRepository.save(new UserEntity(
                UUID.randomUUID(),
                "Platform Admin",
                adminEmail,
                passwordEncoder.encode("admin-password-123"),
                UserRole.ADMIN
        ));
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + adminEmail + "\",\"password\":\"admin-password-123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }
}
