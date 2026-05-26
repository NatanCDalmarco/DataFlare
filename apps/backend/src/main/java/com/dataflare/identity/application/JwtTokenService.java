package com.dataflare.identity.application;

import com.dataflare.identity.infrastructure.UserAccountEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenService {

	private final IdentityProperties identityProperties;
	private SecretKey secretKey;

	public JwtTokenService(IdentityProperties identityProperties) {
		this.identityProperties = identityProperties;
	}

	@PostConstruct
	void initialize() {
		byte[] keyBytes = identityProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8);
		this.secretKey = Keys.hmacShaKeyFor(keyBytes);
	}

	public JwtAccessToken issueAccessToken(UserAccountEntity userAccount) {
		Instant now = Instant.now();
		Instant expiresAt = now.plus(identityProperties.getToken().getAccessTokenTtl());
		String token = Jwts.builder()
			.subject(userAccount.getEmail())
			.issuer(identityProperties.getJwtIssuer())
			.issuedAt(Date.from(now))
			.expiration(Date.from(expiresAt))
			.claim("uid", userAccount.getId().toString())
			.claim("roles", userAccount.getRoles().stream().map(Enum::name).toList())
			.signWith(secretKey)
			.compact();

		return new JwtAccessToken(token, expiresAt);
	}

	public UUID extractUserId(String token) {
		try {
			Claims claims = Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();

			return UUID.fromString(claims.get("uid", String.class));
		}
		catch (Exception exception) {
			throw new InvalidAccessTokenException();
		}
	}
}
