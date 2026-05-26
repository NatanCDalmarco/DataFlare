package com.dataflare.event.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.event.infrastructure.FlaringEventEntity;
import com.dataflare.event.infrastructure.FlaringEventRepository;
import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class EventIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FlaringEventRepository flaringEventRepository;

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
    void operatorCanCreateUpdateDetailAndSubmitEvent() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");

        CatalogIds catalogIds = createCatalog(adminToken, "east-primary");

        String eventId = createAndLoadId(
            post("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-02-20T10:15:30Z",
                    "burnedVolume", 42.125,
                    "description", "Routine maintenance venting window"
                ))),
            "id"
        );

        mockMvc.perform(put("/api/v1/events/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-02-20T11:00:00Z",
                    "burnedVolume", 48.5,
                    "description", "Routine maintenance venting window updated"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.burnedVolume").value(48.5))
            .andExpect(jsonPath("$.equipmentCode").value(catalogIds.equipmentCode()));

        mockMvc.perform(get("/api/v1/events/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(eventId))
            .andExpect(jsonPath("$.unitCode").value(catalogIds.unitCode()))
            .andExpect(jsonPath("$.reasonCode").value(catalogIds.reasonCode()))
            .andExpect(jsonPath("$.status").value("DRAFT"));

        mockMvc.perform(get("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .param("status", "DRAFT")
                .param("unitId", catalogIds.unitId())
                .param("search", "updated"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].id").value(eventId))
            .andExpect(jsonPath("$.content[0].status").value("DRAFT"));

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"))
            .andExpect(jsonPath("$.submittedAt").isNotEmpty())
            .andExpect(jsonPath("$.submittedByUserId").isNotEmpty());

        mockMvc.perform(get("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .param("status", "SUBMITTED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].id", hasItem(eventId)))
            .andExpect(jsonPath("$.content[*].status", hasItem("SUBMITTED")));

        FlaringEventEntity persisted = flaringEventRepository.findById(UUID.fromString(eventId)).orElseThrow();
        assertEquals(EventStatus.SUBMITTED, persisted.getStatus());
    }

    @Test
    void eventEndpointsRejectValidationBadReferencesAndInvalidTransitions() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");

        CatalogIds catalogIds = createCatalog(adminToken, "east-secondary");
        CatalogIds mismatchedCatalogIds = createCatalog(adminToken, "west-mismatch");

        mockMvc.perform(post("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-02-20T10:15:30Z",
                    "burnedVolume", 0,
                    "description", ""
                ))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(post("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", mismatchedCatalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-02-20T10:15:30Z",
                    "burnedVolume", 12.5,
                    "description", "Mismatched references"
                ))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("EVENT_REFERENCE_MISMATCH"));

        String eventId = createAndLoadId(
            post("/api/v1/events")
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-02-20T10:15:30Z",
                    "burnedVolume", 12.5,
                    "description", "Ready to submit"
                ))),
            "id"
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"));

        mockMvc.perform(put("/api/v1/events/{eventId}", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "unitId", catalogIds.unitId(),
                    "equipmentId", catalogIds.equipmentId(),
                    "reasonId", catalogIds.reasonId(),
                    "occurredAt", "2026-02-20T11:00:00Z",
                    "burnedVolume", 14.75,
                    "description", "Should not update"
                ))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("EVENT_STATE_CONFLICT"));

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("EVENT_STATE_CONFLICT"));

        mockMvc.perform(get("/api/v1/events/{eventId}", UUID.randomUUID())
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("EVENT_NOT_FOUND"));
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