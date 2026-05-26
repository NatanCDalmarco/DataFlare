package com.dataflare.identity.api;

import com.dataflare.identity.domain.AuthenticatedUser;

public record CurrentUserResponse(AuthenticatedUserResponse user) {
	public static CurrentUserResponse from(AuthenticatedUser authenticatedUser) {
		return new CurrentUserResponse(AuthenticatedUserResponse.from(authenticatedUser));
	}
}
