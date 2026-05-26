package com.dataflare.identity.api;

import com.dataflare.identity.application.AuthSession;
import java.time.Instant;

public record AuthResponse(
	String accessToken,
	Instant accessTokenExpiresAt,
	String refreshToken,
	Instant refreshTokenExpiresAt,
	AuthenticatedUserResponse user
) {
	public static AuthResponse from(AuthSession authSession) {
		return new AuthResponse(
			authSession.accessToken(),
			authSession.accessTokenExpiresAt(),
			authSession.refreshToken(),
			authSession.refreshTokenExpiresAt(),
			AuthenticatedUserResponse.from(authSession.user())
		);
	}
}
