package com.dataflare.reporting.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import com.dataflare.reporting.infrastructure.EventReportRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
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
class ReportingIntegrationTest {

    private static final String REPORT_OPERATOR_EMAIL = "report-operator@dataflare.local";
    private static final String REPORT_SUPERVISOR_EMAIL = "report-supervisor@dataflare.local";
    private static final String REPORT_MANAGER_EMAIL = "report-manager@dataflare.local";
    private static final String REPORT_AUDITOR_EMAIL = "report-auditor@dataflare.local";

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
        ensureUser(REPORT_OPERATOR_EMAIL, "Report Operator", "Operator123!", RoleName.OPERATOR);
        ensureUser(REPORT_SUPERVISOR_EMAIL, "Report Supervisor", "Supervisor123!", RoleName.SUPERVISOR);
        ensureUser(REPORT_MANAGER_EMAIL, "Report Manager", "Manager123!", RoleName.MANAGER);
        ensureUser(REPORT_AUDITOR_EMAIL, "Report Auditor", "Auditor123!", RoleName.AUDITOR);
    }

    @Test
    void reportingProjectionSupportsFiltersAndExports() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login(REPORT_OPERATOR_EMAIL, "Operator123!");
        String supervisorToken = login(REPORT_SUPERVISOR_EMAIL, "Supervisor123!");
        String managerToken = login(REPORT_MANAGER_EMAIL, "Manager123!");
        String auditorToken = login(REPORT_AUDITOR_EMAIL, "Auditor123!");

        CatalogIds catalogIds = createCatalog(adminToken, "report-main");
        String eventId = createEvent(operatorToken, catalogIds, "Projection-ready event", "2026-03-23T10:00:00Z", 21.75);

        mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "evidence.pdf", MediaType.APPLICATION_PDF_VALUE, "report attachment".getBytes()))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Start report review"))))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/workflows/{eventId}/approve", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Approve report event"))))
            .andExpect(status().isOk());

        awaitReportRow(eventId);

        mockMvc.perform(get("/api/v1/reports/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(auditorToken))
                .param("status", "APPROVED")
                .param("unitId", catalogIds.unitId())
                .param("equipmentId", catalogIds.equipmentId())
                .param("from", Instant.parse("2026-03-23T00:00:00Z").toString())
                .param("to", Instant.parse("2026-03-24T00:00:00Z").toString())
                .param("minBurnedVolume", "20")
                .param("maxBurnedVolume", "25")
                .param("sort", "occurredAt,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].eventId").value(eventId))
            .andExpect(jsonPath("$.content[0].status").value("APPROVED"))
            .andExpect(jsonPath("$.content[0].workflowStatus").value("APPROVED"))
            .andExpect(jsonPath("$.content[0].attachmentCount").value(1))
            .andExpect(jsonPath("$.content[0].submissionCount").value(1))
            .andExpect(jsonPath("$.content[0].unitCode").value(catalogIds.unitCode()))
            .andExpect(jsonPath("$.content[0].equipmentCode").value(catalogIds.equipmentCode()));

        MvcResult csvResult = mockMvc.perform(get("/api/v1/reports/events/export.csv")
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .param("status", "APPROVED"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, org.hamcrest.Matchers.containsString("dataflare-event-report.csv")))
            .andExpect(content().contentType("text/csv"))
            .andReturn();

        String csvBody = csvResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        org.junit.jupiter.api.Assertions.assertTrue(csvBody.contains("eventId,unitCode,unitName"));
        org.junit.jupiter.api.Assertions.assertTrue(csvBody.contains(eventId));
        org.junit.jupiter.api.Assertions.assertTrue(csvBody.contains(catalogIds.unitCode()));

        MvcResult pdfResult = mockMvc.perform(get("/api/v1/reports/events/export.pdf")
                .header(HttpHeaders.AUTHORIZATION, bearer(auditorToken))
                .param("status", "APPROVED"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, org.hamcrest.Matchers.containsString("dataflare-event-report.pdf")))
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andReturn();

        byte[] pdfBytes = pdfResult.getResponse().getContentAsByteArray();
        org.junit.jupiter.api.Assertions.assertTrue(pdfBytes.length > 32);
        org.junit.jupiter.api.Assertions.assertEquals("%PDF", new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII));

        mockMvc.perform(get("/api/v1/reports/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void reportFiltersRejectInvalidRanges() throws Exception {
        String auditorToken = login(REPORT_AUDITOR_EMAIL, "Auditor123!");

        mockMvc.perform(get("/api/v1/reports/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(auditorToken))
                .param("from", "2026-03-24T00:00:00Z")
                .param("to", "2026-03-23T00:00:00Z"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("REPORT_QUERY_VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/reports/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(auditorToken))
                .param("minBurnedVolume", "30")
                .param("maxBurnedVolume", "10"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("REPORT_QUERY_VALIDATION_ERROR"));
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

    private String createEvent(String operatorToken, CatalogIds catalogIds, String description, String occurredAt, double burnedVolume) throws Exception {
        return createAndLoadId(
            post("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", occurredAt,
                    "burnedVolume", burnedVolume,
                    "description", description
                ))),
            "id"
        );
    }

    private CatalogIds createCatalog(String adminToken, String key) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String unitCode = ("u-" + key + "-" + suffix).toUpperCase();
        String equipmentCode = ("eq-" + key + "-" + suffix).toUpperCase();
        String reasonCode = ("reason-" + key + "-" + suffix).toUpperCase();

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

        return new CatalogIds(unitId, unitCode, equipmentId, equipmentCode, reasonId, reasonCode);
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

    private record CatalogIds(
        String unitId,
        String unitCode,
        String equipmentId,
        String equipmentCode,
        String reasonId,
        String reasonCode
    ) {
    }
}