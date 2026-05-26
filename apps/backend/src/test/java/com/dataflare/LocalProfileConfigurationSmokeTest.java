package com.dataflare;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("local")
@SpringBootTest(
	webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
	properties = {
		"spring.datasource.url=jdbc:h2:mem:dataflare-local;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
	}
)
class LocalProfileConfigurationSmokeTest {

	@Autowired
	private Environment environment;

	@Test
	void localProfileLoads() {
		assertEquals("localhost", environment.getProperty("spring.mail.host"));
		assertEquals("31025", environment.getProperty("spring.mail.port"));
		assertEquals("no-reply@dataflare.local", environment.getProperty("dataflare.notification.from-address"));
		assertEquals("true", environment.getProperty("springdoc.api-docs.enabled"));
		assertEquals("true", environment.getProperty("springdoc.swagger-ui.enabled"));
	}
}