package com.dataflare.identity.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class UserAdministrationIntegrationTest {

@Autowired
private MockMvc mockMvc;

@Autowired
private ObjectMapper objectMapper;

@Autowired
private UserAccountRepository userAccountRepository;

@Autowired
private PasswordEncoder passwordEncoder;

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
void adminCanCreateListAndUpdateUsers() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
String suffix = UUID.randomUUID().toString().substring(0, 8);
String email = "manager-" + suffix + "@dataflare.local";
String searchTerm = "manager-" + suffix;

MvcResult createResult = mockMvc.perform(post("/api/v1/users")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"email", email,
"displayName", "Operations Manager",
"password", "Manager123!",
"status", "ACTIVE",
"roles", new String[] {"MANAGER", "AUDITOR"}
))))
.andExpect(status().isCreated())
.andExpect(jsonPath("$.user.email").value(email))
.andExpect(jsonPath("$.user.status").value("ACTIVE"))
.andReturn();

JsonNode createdUser = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("user");
String userId = createdUser.get("id").asText();

mockMvc.perform(get("/api/v1/users")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.param("search", searchTerm))
.andExpect(status().isOk())
.andExpect(jsonPath("$.content[*].email").value(org.hamcrest.Matchers.hasItem(email)));

mockMvc.perform(put("/api/v1/users/{userId}", userId)
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"displayName", "Operations Manager Updated",
"status", "INACTIVE",
"roles", new String[] {"MANAGER"}
))))
.andExpect(status().isOk())
.andExpect(jsonPath("$.user.displayName").value("Operations Manager Updated"))
.andExpect(jsonPath("$.user.status").value("INACTIVE"))
.andExpect(jsonPath("$.user.roles[0]").value("MANAGER"));
}

@Test
void nonAdminCannotAccessUserAdministrationEndpoints() throws Exception {
String operatorToken = login("operator@dataflare.local", "Operator123!");

mockMvc.perform(get("/api/v1/users")
.header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
.andExpect(status().isForbidden())
.andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
}

@Test
void userCreationRejectsValidationAndDuplicateEmail() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");

mockMvc.perform(post("/api/v1/users")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"email", "not-an-email",
"displayName", "",
"password", "short",
"status", "ACTIVE",
"roles", new String[] {}
))))
.andExpect(status().isBadRequest())
.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

mockMvc.perform(post("/api/v1/users")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"email", "admin@dataflare.local",
"displayName", "Duplicate Admin",
"password", "DataflareAdmin123!",
"status", "ACTIVE",
"roles", new String[] {"ADMIN"}
))))
.andExpect(status().isConflict())
.andExpect(jsonPath("$.code").value("USER_ALREADY_EXISTS"));
}

@Test
void adminCannotDeactivateOrRemoveOwnAdminRole() throws Exception {
String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");
String adminId = loadAdminId(adminToken);

mockMvc.perform(put("/api/v1/users/{userId}", adminId)
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
.contentType(MediaType.APPLICATION_JSON)
.content(objectMapper.writeValueAsString(Map.of(
"displayName", "Local Admin",
"status", "INACTIVE",
"roles", new String[] {"ADMIN"}
))))
.andExpect(status().isBadRequest())
.andExpect(jsonPath("$.code").value("SELF_ADMINISTRATION_CONFLICT"));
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

private String loadAdminId(String adminToken) throws Exception {
MvcResult currentUserResult = mockMvc.perform(get("/api/v1/auth/me")
.header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
.andExpect(status().isOk())
.andReturn();

return objectMapper.readTree(currentUserResult.getResponse().getContentAsString()).get("user").get("id").asText();
}

private String bearer(String token) {
return "Bearer " + token;
}
}
