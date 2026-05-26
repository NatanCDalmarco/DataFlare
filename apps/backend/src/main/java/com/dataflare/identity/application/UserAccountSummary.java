package com.dataflare.identity.application;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserAccountSummary(
UUID id,
String email,
String displayName,
UserStatus status,
Set<RoleName> roles,
Instant createdAt,
Instant updatedAt
) {
}
