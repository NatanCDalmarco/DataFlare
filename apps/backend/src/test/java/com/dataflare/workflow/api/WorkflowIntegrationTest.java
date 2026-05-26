package com.dataflare.workflow.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import com.dataflare.reporting.infrastructure.EventReportRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.EnumSet;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class WorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EventReportRepository eventReportRepository;

    @BeforeEach
    void ensureUsersExist() {
        ensureUser("operator@dataflare.local", "Local Operator", "Operator123!", RoleName.OPERATOR);
        ensureUser("supervisor@dataflare.local", "Local Supervisor", "Supervisor123!", RoleName.SUPERVISOR);
        ensureUser("manager@dataflare.local", "Local Manager", "Manager123!", RoleName.MANAGER);
    }

    @Test
    void submittedEventCanMoveThroughReviewAndApproval() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        String supervisorToken = login("supervisor@dataflare.local", "Supervisor123!");
        String managerToken = login("manager@dataflare.local", "Manager123!");

        CatalogIds catalogIds = createCatalog(adminToken, "workflow-approval");
        String eventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"));

        mockMvc.perform(get("/api/v1/workflows/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"))
            .andExpect(jsonPath("$.submissionCount").value(1))
            .andExpect(jsonPath("$.decisions[0].actionType").value("SUBMITTED"));

        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Initial supervisor review started."))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(post("/api/v1/workflows/{eventId}/approve", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Compliance requirements satisfied."))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"))
            .andExpect(jsonPath("$.decisions[2].actionType").value("APPROVED"));

        mockMvc.perform(get("/api/v1/events/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void sentBackEventCanBeEditedReattachedAndResubmitted() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        String supervisorToken = login("supervisor@dataflare.local", "Supervisor123!");

        CatalogIds catalogIds = createCatalog(adminToken, "workflow-sendback");
        String eventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Needs validation review."))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(post("/api/v1/workflows/{eventId}/send-back", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Please clarify the reported volume."))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SENT_BACK"));

        mockMvc.perform(put("/api/v1/events/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-03-22T09:15:00Z",
                    "burnedVolume", 19.875,
                    "description", "Corrected volume after send-back"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SENT_BACK"))
            .andExpect(jsonPath("$.burnedVolume").value(19.875));

        mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "clarification.pdf", MediaType.APPLICATION_PDF_VALUE, "updated evidence".getBytes()))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.fileName").value("clarification.pdf"));

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"));

        mockMvc.perform(get("/api/v1/workflows/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"))
            .andExpect(jsonPath("$.submissionCount").value(2))
            .andExpect(jsonPath("$.decisions[3].actionType").value("SUBMITTED"));
    }

    @Test
    void workflowEndpointsRejectForbiddenRolesInvalidStateAndMissingWorkflow() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        String supervisorToken = login("supervisor@dataflare.local", "Supervisor123!");
        String managerToken = login("manager@dataflare.local", "Manager123!");

        CatalogIds catalogIds = createCatalog(adminToken, "workflow-guards");
        String draftEventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(get("/api/v1/workflows/{eventId}", draftEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("WORKFLOW_NOT_FOUND"));

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", draftEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", draftEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Operator should not review."))))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/workflows/{eventId}/approve", draftEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Cannot approve before review."))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("WORKFLOW_STATE_CONFLICT"));

        mockMvc.perform(post("/api/v1/workflows/{eventId}/approve", draftEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Supervisor should not approve."))))
            .andExpect(status().isForbidden());
    }

    @Test
    void workflowInboxListsProjectedQueueItemsForReviewRoles() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        String supervisorToken = login("supervisor@dataflare.local", "Supervisor123!");
        String managerToken = login("manager@dataflare.local", "Manager123!");

        CatalogIds catalogIds = createCatalog(adminToken, "workflow-inbox");
        String submittedEventId = createEvent(operatorToken, catalogIds);
        String underReviewEventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", submittedEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", underReviewEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", underReviewEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Queue review started."))))
            .andExpect(status().isOk());

        awaitReportRow(submittedEventId);
        awaitReportRow(underReviewEventId);

        mockMvc.perform(get("/api/v1/workflows")
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .param("status", "SUBMITTED")
                .param("status", "UNDER_REVIEW")
                .param("unitId", catalogIds.unitId())
                .param("search", "workflow-ready"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.eventId=='" + submittedEventId + "')].workflowStatus").value(org.hamcrest.Matchers.hasItem("SUBMITTED")))
            .andExpect(jsonPath("$.content[?(@.eventId=='" + underReviewEventId + "')].workflowStatus").value(org.hamcrest.Matchers.hasItem("UNDER_REVIEW")));

        mockMvc.perform(get("/api/v1/workflows")
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .param("status", "UNDER_REVIEW"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.eventId=='" + underReviewEventId + "')].workflowStatus").value(org.hamcrest.Matchers.hasItem("UNDER_REVIEW")));

        mockMvc.perform(get("/api/v1/workflows")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    private void ensureUser(String email, String displayName, String password, RoleName roleName) {
        UserAccountEntity userAccount = userAccountRepository.findByEmailIgnoreCase(email)
            .orElseGet(UserAccountEntity::new);
        userAccount.setEmail(email);
        userAccount.setDisplayName(displayName);
        userAccount.setPasswordHash(passwordEncoder.encode(password));
        userAccount.setStatus(UserStatus.ACTIVE);
        userAccount.setRoles(EnumSet.of(roleName));
        userAccountRepository.save(userAccount);
    }

    private String createEvent(String operatorToken, CatalogIds catalogIds) throws Exception {
        return createAndLoadId(
            post("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-03-22T08:30:00Z",
                    "burnedVolume", 17.5,
                    "description", "Workflow-ready event"
                ))),
            "id"
        );
    }

    private CatalogIds createCatalog(String adminToken, String key) throws Exception {
        String normalizedKey = key.toLowerCase();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String unitCode = ("u-" + normalizedKey + "-" + suffix).toUpperCase();
        String equipmentCode = ("flare-" + normalizedKey + "-" + suffix).toUpperCase();
        String reasonCode = (normalizedKey.replace('-', '_') + "_" + suffix).toUpperCase();

        String unitId = createAndLoadId(
            post("/api/v1/catalog/units")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "code", unitCode.toLowerCase(),
                    "name", "Unit " + key + " " + suffix,
                    "status", "ACTIVE"
                ))),
            "id"
        );

        String equipmentId = createAndLoadId(
            post("/api/v1/catalog/equipment")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", unitId,
                    "code", equipmentCode.toLowerCase(),
                    "name", "Equipment " + key + " " + suffix,
                    "status", "ACTIVE"
                ))),
            "id"
        );

        String reasonId = createAndLoadId(
            post("/api/v1/catalog/reasons")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "code", reasonCode.toLowerCase(),
                    "name", "Reason " + key + " " + suffix,
                    "description", "Reason description " + suffix,
                    "status", "ACTIVE"
                ))),
            "id"
        );

        return new CatalogIds(unitId, equipmentId, reasonId);
    }

    private String login(String email, String password) throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "email", email,
                    "password", password
                ))))
            .andExpect(status().isOk())
            .andReturn();

        return objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String createAndLoadId(MockHttpServletRequestBuilder requestBuilder, String fieldName) throws Exception {
        MvcResult createResult = mockMvc.perform(requestBuilder)
            .andExpect(status().isCreated())
            .andReturn();

        JsonNode body = objectMapper.readTree(createResult.getResponse().getContentAsString());
        return body.get(fieldName).asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private void awaitReportRow(String eventId) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2_000;
        UUID reportId = UUID.fromString(eventId);
        while (System.currentTimeMillis() < deadline) {
            if (eventReportRepository.findById(reportId).isPresent()) {
                return;
            }
            Thread.sleep(50);
        }
        throw new AssertionError("Timed out waiting for reporting projection for event " + eventId);
    }

    private record CatalogIds(String unitId, String equipmentId, String reasonId) {
    }
}