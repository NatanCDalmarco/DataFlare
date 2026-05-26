package com.dataflare.identity.application;

import com.dataflare.identity.domain.AuthenticatedUser;
import java.time.Instant;

public record AuthSession(
	String accessToken,
	Instant accessTokenExpiresAt,
	String refreshToken,
	Instant refreshTokenExpiresAt,
	AuthenticatedUser user
) {
}
