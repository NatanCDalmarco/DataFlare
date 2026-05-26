package com.dataflare.identity.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dataflare.platform.observability.CorrelationIdContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void loginReturnsTokensForTheSeededAdmin() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(Map.of(
					"email", "admin@dataflare.local",
					"password", "DataflareAdmin123!"
				))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.accessToken").isString())
			.andExpect(jsonPath("$.refreshToken").isString())
			.andExpect(jsonPath("$.user.email").value("admin@dataflare.local"))
			.andExpect(jsonPath("$.user.roles").isArray())
			.andExpect(jsonPath("$.user.roles[0]").value("ADMIN"));
	}

	@Test
	void invalidCredentialsFailPredictably() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(Map.of(
					"email", "admin@dataflare.local",
					"password", "wrong-password"
				))))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
	}

	@Test
	void refreshRotatesTheStoredRefreshToken() throws Exception {
		MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(Map.of(
					"email", "admin@dataflare.local",
					"password", "DataflareAdmin123!"
				))))
			.andExpect(status().isOk())
			.andReturn();

		String originalRefreshToken = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("refreshToken").asText();

		mockMvc.perform(post("/api/v1/auth/refresh")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(Map.of("refreshToken", originalRefreshToken))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.accessToken").isString())
			.andExpect(jsonPath("$.refreshToken").isString());

		mockMvc.perform(post("/api/v1/auth/refresh")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(Map.of("refreshToken", originalRefreshToken))))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));
	}

	@Test
	void currentUserEndpointRequiresAndReturnsJwtAuthentication() throws Exception {
		mockMvc.perform(get("/api/v1/auth/me"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));

		MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(Map.of(
					"email", "admin@dataflare.local",
					"password", "DataflareAdmin123!"
				))))
			.andExpect(status().isOk())
			.andReturn();

		String accessToken = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("accessToken").asText();

		mockMvc.perform(get("/api/v1/auth/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.user.email").value("admin@dataflare.local"))
			.andExpect(jsonPath("$.user.roles").isArray())
			.andExpect(jsonPath("$.user.roles[0]").value("ADMIN"));
	}

	@Test
	void malformedLoginPayloadReturnsStableErrorCodeAndCorrelationHeader() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
				.header(CorrelationIdContext.HEADER_NAME, "corr-malformed-login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{invalid-json"))
			.andExpect(status().isBadRequest())
			.andExpect(header().string(CorrelationIdContext.HEADER_NAME, "corr-malformed-login"))
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}

	@Test
	void invalidAccessTokenReturnsStableErrorCodeAndCorrelationHeader() throws Exception {
		mockMvc.perform(get("/api/v1/auth/me")
				.header(CorrelationIdContext.HEADER_NAME, "corr-invalid-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
			.andExpect(status().isUnauthorized())
			.andExpect(header().string(CorrelationIdContext.HEADER_NAME, "corr-invalid-token"))
			.andExpect(jsonPath("$.code").value("INVALID_ACCESS_TOKEN"));
	}
}
