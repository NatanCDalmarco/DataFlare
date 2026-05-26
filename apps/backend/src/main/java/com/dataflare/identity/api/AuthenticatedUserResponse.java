package com.dataflare.identity.api;

import com.dataflare.identity.domain.AuthenticatedUser;
import java.util.Set;
import java.util.UUID;

public record AuthenticatedUserResponse(
	UUID id,
	String email,
	String displayName,
	Set<String> roles
) {
	public static AuthenticatedUserResponse from(AuthenticatedUser authenticatedUser) {
		return new AuthenticatedUserResponse(
			authenticatedUser.userId(),
			authenticatedUser.email(),
			authenticatedUser.displayName(),
			authenticatedUser.roles().stream().map(Enum::name).collect(java.util.stream.Collectors.toUnmodifiableSet())
		);
	}
}
