package com.dataflare.platform.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "dataflare.web.cors.allowed-origins[0]=http://localhost:33100",
    "dataflare.web.cors.allowed-origins[1]=http://127.0.0.1:33100",
    "dataflare.web.cors.allowed-origins[2]=http://localhost:33101",
    "dataflare.web.cors.allowed-origins[3]=http://127.0.0.1:33101"
})
class SecurityCorsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {
        "http://localhost:33100",
        "http://localhost:33101"
    })
    void preflightRequestsToProtectedApiEndpointsAreAllowed(String origin) throws Exception {
        mockMvc.perform(options("/api/v1/events")
                .header("Origin", origin)
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization,content-type"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", origin));
    }
}