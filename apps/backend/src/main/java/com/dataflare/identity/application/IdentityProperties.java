package com.dataflare.identity.application;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "dataflare.identity")
public class IdentityProperties {

	@NotBlank
	private String jwtIssuer = "dataflare-backend";

	@NotBlank
	private String jwtSecret = "dataflare-phase-1-local-jwt-secret-key-change-before-production";

	@Valid
	private Token token = new Token();

	@Valid
	private SeedLocalAdmin seedLocalAdmin = new SeedLocalAdmin();

	@Getter
	@Setter
	public static class Token {
		private Duration accessTokenTtl = Duration.ofMinutes(15);
		private Duration refreshTokenTtl = Duration.ofDays(7);
	}

	@Getter
	@Setter
	public static class SeedLocalAdmin {
		private boolean enabled;

		@Email
		@NotBlank
		private String email = "admin@dataflare.local";

		@NotBlank
		private String password = "DataflareAdmin123!";

		@NotBlank
		private String displayName = "Local Admin";
	}
}
