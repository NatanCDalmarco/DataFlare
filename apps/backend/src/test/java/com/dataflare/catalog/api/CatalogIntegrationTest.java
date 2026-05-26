package com.dataflare.catalog.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.catalog.application.CatalogItemInactiveException;
import com.dataflare.catalog.application.CatalogReferenceFacade;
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
class CatalogIntegrationTest {

@Autowired
private MockMvc mockMvc;

@Autowired
private ObjectMapper objectMapper;

@Autowired
private CatalogReferenceFacade catalogReferenceFacade;

@Autowired
private UserAccountRepository userAccountRepository;

@Autowired
private PasswordEncoder passwordEncoder;

@BeforeEach
void ensureReadOnlyUsersExist() {
ensureUser("operator@dataflare.local", "Local Operator", "Operator123!", RoleName.OPERATOR);
ensureUser("supervisor@dataflare.local", "Local Supervisor", "Supervisor123!", RoleName.SUPERVISOR);
ensureUser("manager@dataflare.local", "Local Manager", "Manager123!", RoleName.MANAGER);
ensureUser("auditor@dataflare.local", "Local Auditor", "Auditor123!", RoleName.AUDITOR);
}

@Test
void adminCanCreateListAndUpdateCatalogReferences() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");

String unitId = createAndLoadId(
post("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "u-north",
"name", "North Platform",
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
"code", "flare-01",
"name", "Primary Flare Stack",
"status", "ACTIVE"
))),
"id"
);

String reasonId = createAndLoadId(
post("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "maint",
"name", "Maintenance",
"description", "Scheduled operational maintenance",
"status", "ACTIVE"
))),
"id"
);

mockMvc.perform(get("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.param("search", "north"))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[0].code").value("U-NORTH"));

mockMvc.perform(get("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.param("unitId", unitId))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[0].code").value("FLARE-01"))
.andExpect(jsonPath("$.content[0].unitCode").value("U-NORTH"));

mockMvc.perform(get("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.param("search", "maintenance"))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[0].code").value("MAINT"));

assertEquals("U-NORTH", catalogReferenceFacade.requireActiveOperationalUnit(UUID.fromString(unitId)).code());
assertEquals("FLARE-01", catalogReferenceFacade.requireActiveEquipment(UUID.fromString(equipmentId)).code());
assertEquals("MAINT", catalogReferenceFacade.requireActiveReason(UUID.fromString(reasonId)).code());

mockMvc.perform(put("/api/v1/catalog/units/{unitId}", unitId)
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "u-north",
"name", "North Platform Updated",
"status", "INACTIVE"
))))
.andExpect(status().isOk())
.andExpect(jsonPath("$.name").value("North Platform Updated"))
.andExpect(jsonPath("$.status").value("INACTIVE"));

mockMvc.perform(put("/api/v1/catalog/equipment/{equipmentId}", equipmentId)
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"unitId", unitId,
"code", "flare-01",
"name", "Primary Flare Stack Updated",
"status", "INACTIVE"
))))
.andExpect(status().isOk())
.andExpect(jsonPath("$.name").value("Primary Flare Stack Updated"))
.andExpect(jsonPath("$.status").value("INACTIVE"));

mockMvc.perform(put("/api/v1/catalog/reasons/{reasonId}", reasonId)
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "maint",
"name", "Maintenance",
"description", "Deferred maintenance window",
"status", "INACTIVE"
))))
.andExpect(status().isOk())
.andExpect(jsonPath("$.description").value("Deferred maintenance window"))
.andExpect(jsonPath("$.status").value("INACTIVE"));

assertThrows(CatalogItemInactiveException.class, () -> catalogReferenceFacade.requireActiveReason(UUID.fromString(reasonId)));
}

@Test
void duplicateSensitiveFieldsAreRejected() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
String unitId = createAndLoadId(
post("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "dup-unit",
"name", "Duplicate Sensitive Unit",
"status", "ACTIVE"
))),
"id"
);

mockMvc.perform(post("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "dup-unit",
"name", "Another Unit",
"status", "ACTIVE"
))))
.andExpect(status().isConflict())
.andExpect(jsonPath("$.code").value("CATALOG_ITEM_ALREADY_EXISTS"));

mockMvc.perform(post("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"unitId", unitId,
"code", "dup-equip",
"name", "Separator A",
"status", "ACTIVE"
))))
.andExpect(status().isCreated());

mockMvc.perform(post("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"unitId", unitId,
"code", "dup-equip",
"name", "Separator B",
"status", "ACTIVE"
))))
.andExpect(status().isConflict())
.andExpect(jsonPath("$.code").value("CATALOG_ITEM_ALREADY_EXISTS"));

mockMvc.perform(post("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "dup-reason",
"name", "Emergency Venting",
"description", "Initial reason",
"status", "ACTIVE"
))))
.andExpect(status().isCreated());

mockMvc.perform(post("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "another-reason",
"name", "Emergency Venting",
"description", "Duplicate name",
"status", "ACTIVE"
))))
.andExpect(status().isConflict())
.andExpect(jsonPath("$.code").value("CATALOG_ITEM_ALREADY_EXISTS"));
}

@Test
void catalogEndpointsRejectValidationAndMissingReferences() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");

mockMvc.perform(post("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "",
"name", "",
"status", "ACTIVE"
))))
.andExpect(status().isBadRequest())
.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

mockMvc.perform(post("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"unitId", UUID.randomUUID().toString(),
"code", "orphan-equip",
"name", "Orphan Equipment",
"status", "ACTIVE"
))))
.andExpect(status().isNotFound())
.andExpect(jsonPath("$.code").value("CATALOG_ITEM_NOT_FOUND"));

mockMvc.perform(get("/api/v1/catalog/reasons/{reasonId}", UUID.randomUUID())
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
.andExpect(status().isNotFound())
.andExpect(jsonPath("$.code").value("CATALOG_ITEM_NOT_FOUND"));
}

@Test
void catalogReadEndpointsAreAvailableToOperationalAndReviewRolesWhileWritesStayAdminOnly() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
String operatorToken = login("operator@dataflare.local", "Operator123!");
String supervisorToken = login("supervisor@dataflare.local", "Supervisor123!");
String managerToken = login("manager@dataflare.local", "Manager123!");
String auditorToken = login("auditor@dataflare.local", "Auditor123!");

String unitId = createAndLoadId(
post("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "u-operator-read",
"name", "Operator Read Unit",
"status", "ACTIVE"
))),
"id"
);

createAndLoadId(
post("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"unitId", unitId,
"code", "eq-operator-read",
"name", "Operator Read Equipment",
"status", "ACTIVE"
))),
"id"
);

createAndLoadId(
post("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "reason-operator-read",
"name", "Operator Read Reason",
"description", "Readable by operators for event forms",
"status", "ACTIVE"
))),
"id"
);

mockMvc.perform(get("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
.param("status", "ACTIVE"))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[*].code").value(org.hamcrest.Matchers.hasItem("U-OPERATOR-READ")));

mockMvc.perform(get("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(supervisorToken))
.param("status", "ACTIVE"))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[*].code").value(org.hamcrest.Matchers.hasItem("U-OPERATOR-READ")));

mockMvc.perform(get("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(managerToken))
.param("unitId", unitId))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[*].code").value(org.hamcrest.Matchers.hasItem("EQ-OPERATOR-READ")));

mockMvc.perform(get("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(auditorToken))
.param("search", "read reason"))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[*].code").value(org.hamcrest.Matchers.hasItem("REASON-OPERATOR-READ")));

mockMvc.perform(get("/api/v1/catalog/equipment")
.header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
.param("unitId", unitId))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[0].code").value("EQ-OPERATOR-READ"));

mockMvc.perform(get("/api/v1/catalog/reasons")
.header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
.param("search", "read reason"))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[0].code").value("REASON-OPERATOR-READ"));

mockMvc.perform(post("/api/v1/catalog/units")
.header(HttpHeaders.AUTHORIZATION, bearer(operatorToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"code", "u-should-fail",
"name", "Should Fail",
"status", "ACTIVE"
))))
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
}