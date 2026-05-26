package com.dataflare.platform.api;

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
class PlatformObservabilityIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void healthEndpointRemainsPublicAndPropagatesCorrelationHeader() throws Exception {
		mockMvc.perform(get("/actuator/health")
				.header(CorrelationIdContext.HEADER_NAME, "corr-health-check"))
			.andExpect(status().isOk())
			.andExpect(header().string(CorrelationIdContext.HEADER_NAME, "corr-health-check"))
			.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void metricsEndpointRequiresAdminAuthentication() throws Exception {
		mockMvc.perform(get("/actuator/metrics")
				.header(CorrelationIdContext.HEADER_NAME, "corr-metrics-public"))
			.andExpect(status().isUnauthorized())
			.andExpect(header().string(CorrelationIdContext.HEADER_NAME, "corr-metrics-public"))
			.andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));

		String adminToken = login("admin@dataflare.local", "DataflareAdmin123!");

		mockMvc.perform(get("/actuator/metrics")
				.header(CorrelationIdContext.HEADER_NAME, "corr-metrics-admin")
				.header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
			.andExpect(status().isOk())
			.andExpect(header().string(CorrelationIdContext.HEADER_NAME, "corr-metrics-admin"))
			.andExpect(jsonPath("$.names").isArray());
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

	private String bearer(String token) {
		return "Bearer " + token;
	}
}