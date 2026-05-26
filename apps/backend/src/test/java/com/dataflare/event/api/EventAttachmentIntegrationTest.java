package com.dataflare.event.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.event.infrastructure.EventAttachmentEntity;
import com.dataflare.event.infrastructure.EventAttachmentRepository;
import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.EnumSet;
import java.util.List;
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
class EventAttachmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EventAttachmentRepository eventAttachmentRepository;

    @BeforeEach
    void ensureOperatorUserExists() {
        if (userAccountRepository.existsByEmailIgnoreCase("operator@dataflare.local")) {
            return;
        }
        UserAccountEntity userAccount = new UserAccountEntity();
        userAccount.setEmail("operator@dataflare.local");
        userAccount.setDisplayName("Local Operator");
        userAccount.setPasswordHash(passwordEncoder.encode("Operator123!"));
        userAccount.setStatus(UserStatus.ACTIVE);
        userAccount.setRoles(EnumSet.of(RoleName.OPERATOR));
        userAccountRepository.save(userAccount);
    }

    @Test
    void operatorCanUploadListDetailAndVersionAttachments() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        CatalogIds catalogIds = createCatalog(adminToken, "attachment-primary");
        String eventId = createEvent(operatorToken, catalogIds);

        String firstAttachmentId = uploadAttachment(eventId, operatorToken, "evidence.csv", "text/csv", "line1,line2".getBytes())
            .get("id").asText();

        JsonNode secondUpload = uploadAttachment(eventId, operatorToken, "evidence.csv", "text/csv", "line1,line2,line3".getBytes());

        mockMvc.perform(get("/api/v1/events/{eventId}/attachments", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fileName").value("evidence.csv"))
            .andExpect(jsonPath("$[0].versionNumber").value(1))
            .andExpect(jsonPath("$[1].fileName").value("evidence.csv"))
            .andExpect(jsonPath("$[1].versionNumber").value(2));

        mockMvc.perform(get("/api/v1/events/{eventId}/attachments/{attachmentId}", eventId, firstAttachmentId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(firstAttachmentId))
            .andExpect(jsonPath("$.fileExtension").value("csv"))
            .andExpect(jsonPath("$.versionNumber").value(1));

        List<EventAttachmentEntity> attachments = eventAttachmentRepository.findAllByEventIdOrderByCreatedAtAsc(UUID.fromString(eventId));
        org.junit.jupiter.api.Assertions.assertEquals(2, attachments.size());
        org.junit.jupiter.api.Assertions.assertEquals(2, secondUpload.get("versionNumber").asInt());
    }

    @Test
    void attachmentEndpointsRejectInvalidFilesAndStateViolations() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        CatalogIds catalogIds = createCatalog(adminToken, "attachment-validation");
        String eventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "malware.exe", MediaType.APPLICATION_OCTET_STREAM_VALUE, new byte[] {1, 2, 3}))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("ATTACHMENT_VALIDATION_ERROR"));

        byte[] largePayload = new byte[(20 * 1024 * 1024) + 1];
        mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "oversize.pdf", MediaType.APPLICATION_PDF_VALUE, largePayload))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("ATTACHMENT_VALIDATION_ERROR"));

        mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "empty.pdf", MediaType.APPLICATION_PDF_VALUE, new byte[0]))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("ATTACHMENT_VALIDATION_ERROR"));

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", "after-submit.pdf", MediaType.APPLICATION_PDF_VALUE, "submitted".getBytes()))
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("EVENT_STATE_CONFLICT"));
    }

    @Test
    void attachmentEndpointsRejectMissingEventAndMissingAttachment() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        CatalogIds catalogIds = createCatalog(adminToken, "attachment-missing");
        String eventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(get("/api/v1/events/{eventId}/attachments", UUID.randomUUID())
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("EVENT_NOT_FOUND"));

        mockMvc.perform(get("/api/v1/events/{eventId}/attachments/{attachmentId}", eventId, UUID.randomUUID())
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("ATTACHMENT_NOT_FOUND"));
    }

    private JsonNode uploadAttachment(String eventId, String token, String fileName, String contentType, byte[] content) throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/v1/events/{eventId}/attachments", eventId)
                .file(new MockMultipartFile("file", fileName, contentType, content))
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
            .andExpect(status().isCreated())
            .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString());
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
                    "occurredAt", "2026-03-10T08:30:00Z",
                    "burnedVolume", 15.75,
                    "description", "Attachment ready event"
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

    private record CatalogIds(String unitId, String equipmentId, String reasonId) {
    }
}