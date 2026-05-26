package com.dataflare.notification.application;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import com.dataflare.notification.domain.EmailDeliveryProvider;
import com.dataflare.notification.domain.NotificationEmail;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.EnumSet;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
class NotificationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private EmailDeliveryProvider emailDeliveryProvider;

    @BeforeEach
    void ensureUsersExist() {
        ensureUser("operator@dataflare.local", "Local Operator", "Operator123!", RoleName.OPERATOR);
        ensureUser("supervisor@dataflare.local", "Local Supervisor", "Supervisor123!", RoleName.SUPERVISOR);
        ensureUser("manager@dataflare.local", "Local Manager", "Manager123!", RoleName.MANAGER);
    }

    @Test
    void submittedEventNotifiesReviewers() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");

        CatalogIds catalogIds = createCatalog(adminToken, "notification-submit");
        String eventId = createEvent(operatorToken, catalogIds);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", eventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());

        ArgumentCaptor<NotificationEmail> captor = ArgumentCaptor.forClass(NotificationEmail.class);
        verify(emailDeliveryProvider, atLeast(2)).send(captor.capture());
        org.junit.jupiter.api.Assertions.assertTrue(captor.getAllValues().stream().anyMatch(email -> email.to().equals("supervisor@dataflare.local")));
        org.junit.jupiter.api.Assertions.assertTrue(captor.getAllValues().stream().anyMatch(email -> email.to().equals("manager@dataflare.local")));
        org.junit.jupiter.api.Assertions.assertTrue(captor.getAllValues().stream().allMatch(email -> email.subject().contains("Event submitted for review")));
    }

    @Test
    void workflowOutcomesNotifyTheOperator() throws Exception {
        String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
        String operatorToken = login("operator@dataflare.local", "Operator123!");
        String supervisorToken = login("supervisor@dataflare.local", "Supervisor123!");
        String managerToken = login("manager@dataflare.local", "Manager123!");

        CatalogIds firstCatalog = createCatalog(adminToken, "notification-sendback");
        String firstEventId = createEvent(operatorToken, firstCatalog);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", firstEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", firstEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Needs correction."))))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/workflows/{eventId}/send-back", firstEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Please clarify the reported volume."))))
            .andExpect(status().isOk());

        CatalogIds secondCatalog = createCatalog(adminToken, "notification-approve");
        String secondEventId = createEvent(operatorToken, secondCatalog);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", secondEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", secondEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Ready for approval."))))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/workflows/{eventId}/approve", secondEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Approved for compliance."))))
            .andExpect(status().isOk());

        CatalogIds thirdCatalog = createCatalog(adminToken, "notification-reject");
        String thirdEventId = createEvent(operatorToken, thirdCatalog);

        mockMvc.perform(post("/api/v1/events/{eventId}/submit", thirdEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/workflows/{eventId}/review", thirdEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Escalating for rejection."))))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/workflows/{eventId}/reject", thirdEventId)
                .header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("justification", "Rejected for inconsistent evidence."))))
            .andExpect(status().isOk());

        ArgumentCaptor<NotificationEmail> captor = ArgumentCaptor.forClass(NotificationEmail.class);
        verify(emailDeliveryProvider, atLeast(7)).send(captor.capture());

        long operatorNotifications = captor.getAllValues().stream()
            .filter(email -> email.to().equals("operator@dataflare.local"))
            .count();
        org.junit.jupiter.api.Assertions.assertTrue(operatorNotifications >= 3);
        org.junit.jupiter.api.Assertions.assertTrue(captor.getAllValues().stream().anyMatch(email -> email.subject().contains("Event sent back")));
        org.junit.jupiter.api.Assertions.assertTrue(captor.getAllValues().stream().anyMatch(email -> email.subject().contains("Event approved")));
        org.junit.jupiter.api.Assertions.assertTrue(captor.getAllValues().stream().anyMatch(email -> email.subject().contains("Event rejected")));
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
                    "description", "Notification-ready event"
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