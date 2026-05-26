package com.dataflare.identity.domain;

import java.util.Set;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record AuthenticatedUser(
	UUID userId,
	String email,
	String displayName,
	Set<RoleName> roles
) {
	public Set<GrantedAuthority> authorities() {
		return roles.stream()
			.map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
			.map(GrantedAuthority.class::cast)
			.collect(java.util.stream.Collectors.toUnmodifiableSet());
	}
}
