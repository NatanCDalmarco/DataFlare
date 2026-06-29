package com.dataflare.platform.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class ProductionCorsDefaultsIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void preflightRequestsFromRenderFrontendAreAllowedByDefault() throws Exception {
		mockMvc.perform(options("/api/v1/auth/login")
				.header("Origin", "https://dataflare-frontend.onrender.com")
				.header("Access-Control-Request-Method", "POST")
				.header("Access-Control-Request-Headers", "content-type"))
			.andExpect(status().isOk())
			.andExpect(header().string("Access-Control-Allow-Origin", "https://dataflare-frontend.onrender.com"));
	}
}