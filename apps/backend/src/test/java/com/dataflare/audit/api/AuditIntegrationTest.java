package com.dataflare.audit.api;

import com.dataflare.audit.domain.AuditActionType;
import com.dataflare.audit.domain.AuditAggregateType;
import com.dataflare.audit.infrastructure.AuditRecordRepository;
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
import com.dataflare.platform.observability.CorrelationIdContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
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
class AuditIntegrationTest {

    private static final String AUDIT_OPERATOR_EMAIL = "audit-operator@dataflare.local";
    private static final String AUDIT_SUPERVISOR_EMAIL = "audit-supervisor@dataflare.local";
    private static final String AUDIT_MANAGER_EMAIL = "audit-manager@dataflare.local";
    private static final String AUDIT_AUDITOR_EMAIL = "audit-auditor@dataflare.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditRecordRepository auditRecordRepository;

    @BeforeEach
    void ensureUsersExist() {
        ensureUser(AUDIT_OPERATOR_EMAIL, "Audit Operator", "Operator123!", RoleName.OPERATOR);
        ensureUser(AUDIT_SUPERVISOR_EMAIL, "Audit Supervisor", "Supervisor123!", RoleName.SUPERVISOR);
        ensureUser(AUDIT_MANAGER_EMAIL, "Audit Manager", "Manager123!", RoleName.MANAGER);
        ensureUser(AUDIT_AUDITOR_EMAIL, "Audit Auditor", "Auditor123!", RoleName.AUDITOR);
    }

    @Test
    void auditQueriesExposeEventAndWorkflowRecordsThroughFilters() throws Exception {
        String approvalCorrelationId = "corr-audit-approval";
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login(AUDIT_OPERATOR_EMAIL, "Operator123!");
        String supervisorToken = login(AUDIT_SUPERVISOR_EMAIL, "Supervisor123!");
        String managerToken = login(AUDIT_MANAGER_EMAIL, "Manager123!");
        String auditorToken = login(AUDIT_AUDITOR_EMAIL, "Auditor123!");

        CatalogIds catalogIds = createCatalog(adminToken, "audit-main");
        String eventId = createEvent(operatorToken, catalogIds, "Initial auditable event");

        mockMvc.perform(put("/api/v1/events/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-03-22T08:45:00Z",
                    "burnedVolume", 18.25,
                    "description", "Updated auditable event"
                ))))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        MvcResult workflowResult = mockMvc.perform(post("/api/v1/workflows/{eventId}/review", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Audit review started."))))
            .andExpect(status().isOk())
            .andReturn();

        String workflowId = objectMapper.readTree(workflowResult.getResponse().getContentAsString()).get("workflowId").asText();

        String managerId = loadCurrentUserId(managerToken);
        Instant windowStart = Instant.now().minusSeconds(300);

        mockMvc.perform(post("/api/v1/workflows/{eventId}/approve", eventId)
        .header(CorrelationIdContext.HEADER_NAME, approvalCorrelationId)
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Approved for audit coverage."))))
            .andExpect(status().isOk());

        Instant windowEnd = Instant.now().plusSeconds(300);

        awaitAuditRecord(AuditAggregateType.EVENT, UUID.fromString(eventId), AuditActionType.EVENT_SUBMITTED);
        awaitAuditRecord(AuditAggregateType.WORKFLOW, UUID.fromString(workflowId), AuditActionType.WORKFLOW_APPROVED);
        awaitAuditRecord(null, UUID.fromString(workflowId), AuditActionType.WORKFLOW_APPROVED);

        mockMvc.perform(get("/api/v1/audit")
                .header(HttpHeaders.AUTHORIZATION, bearer(auditorToken))
                .param("aggregateType", "EVENT")
                .param("aggregateId", eventId)
                .param("sort", "occurredAt,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].actionType").value("EVENT_CREATED"))
            .andExpect(jsonPath("$.content[1].actionType").value("EVENT_UPDATED"))
            .andExpect(jsonPath("$.content[2].actionType").value("EVENT_SUBMITTED"));

        mockMvc.perform(get("/api/v1/audit")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .param("aggregateType", "WORKFLOW")
                .param("aggregateId", workflowId)
                .param("sort", "occurredAt,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].actionType").value("WORKFLOW_REVIEW_STARTED"))
            .andExpect(jsonPath("$.content[1].actionType").value("WORKFLOW_APPROVED"))
            .andExpect(jsonPath("$.content[1].correlationId").value(approvalCorrelationId))
            .andExpect(jsonPath("$.content[1].payload.eventId").value(eventId));

        mockMvc.perform(get("/api/v1/audit")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .param("actorUserId", managerId)
                .param("from", windowStart.toString())
                .param("to", windowEnd.toString())
                .param("sort", "occurredAt,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].actionType").value("WORKFLOW_APPROVED"));
    }

    @Test
    void attachmentAuditRecordsArePersistedAndUnauthorizedUsersCannotQueryAudit() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login(AUDIT_OPERATOR_EMAIL, "Operator123!");

        CatalogIds catalogIds = createCatalog(adminToken, "audit-attachment");
        String eventId = createEvent(operatorToken, catalogIds, "Attachment audit event");

        MvcResult attachmentResult = mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "evidence.pdf", MediaType.APPLICATION_PDF_VALUE, "audit attachment".getBytes()))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isCreated())
            .andReturn();

        String attachmentId = objectMapper.readTree(attachmentResult.getResponse().getContentAsString()).get("id").asText();

    awaitAuditRecord(AuditAggregateType.ATTACHMENT, UUID.fromString(attachmentId), AuditActionType.ATTACHMENT_REGISTERED);

        mockMvc.perform(get("/api/v1/audit")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .param("aggregateType", "ATTACHMENT")
                .param("aggregateId", attachmentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].actionType").value("ATTACHMENT_REGISTERED"))
            .andExpect(jsonPath("$.content[0].payload.eventId").value(eventId));

        mockMvc.perform(get("/api/v1/audit")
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

    private String createEvent(String operatorToken, CatalogIds catalogIds, String description) throws Exception {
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
                    "description", description
                ))),
            "id"
        );
    }

    private CatalogIds createCatalog(String adminToken, String key) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        String unitId = createAndLoadId(
            post("/api/v1/catalog/units")
                .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "code", ("u-" + key + "-" + suffix).toLowerCase(),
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
                    "code", ("eq-" + key + "-" + suffix).toLowerCase(),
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
                    "code", ("reason-" + key + "-" + suffix).toLowerCase(),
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

    private String loadCurrentUserId(String token) throws Exception {
        MvcResult currentUserResult = mockMvc.perform(get("/api/v1/auth/me")
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode user = objectMapper.readTree(currentUserResult.getResponse().getContentAsString()).get("user");
        return user.get("id").asText();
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

    private void awaitAuditRecord(AuditAggregateType aggregateType, UUID aggregateId, AuditActionType actionType) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2_000;
        while (System.currentTimeMillis() < deadline) {
            boolean found = auditRecordRepository.findAll().stream().anyMatch(record ->
                (aggregateType == null || record.getAggregateType() == aggregateType)
                    && record.getAggregateId().equals(aggregateId)
                    && record.getActionType() == actionType
            );
            if (found) {
                return;
            }
            Thread.sleep(50);
        }
        throw new AssertionError("Timed out waiting for audit record " + actionType + " on aggregate " + aggregateId);
    }

    private record CatalogIds(String unitId, String equipmentId, String reasonId) {
    }
}
