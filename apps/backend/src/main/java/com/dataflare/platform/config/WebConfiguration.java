package com.dataflare.platform.config;

import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(WebCorsProperties.class)
public class WebConfiguration implements WebMvcConfigurer {

	private static final String[] ALLOWED_METHODS = {"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"};

	private final WebCorsProperties webCorsProperties;

	public WebConfiguration(WebCorsProperties webCorsProperties) {
		this.webCorsProperties = webCorsProperties;
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		List<String> allowedOrigins = webCorsProperties.allowedOrigins();
		if (allowedOrigins.isEmpty()) {
			return;
		}

		registry.addMapping("/api/v1/**")
			.allowedOrigins(allowedOrigins.toArray(String[]::new))
			.allowedMethods(ALLOWED_METHODS)
			.allowedHeaders("*")
			.exposedHeaders("Location")
			.allowCredentials(true);
	}
}