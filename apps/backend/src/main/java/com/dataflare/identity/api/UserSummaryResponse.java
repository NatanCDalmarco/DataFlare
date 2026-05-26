package com.dataflare.identity.api;

import com.dataflare.identity.application.UserAccountSummary;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.UUID;

public record UserSummaryResponse(
UUID id,
String email,
String displayName,
String status,
LinkedHashSet<String> roles,
Instant createdAt,
Instant updatedAt
) {
public static UserSummaryResponse from(UserAccountSummary userAccountSummary) {
return new UserSummaryResponse(
userAccountSummary.id(),
userAccountSummary.email(),
userAccountSummary.displayName(),
userAccountSummary.status().name(),
userAccountSummary.roles().stream().map(Enum::name).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new)),
userAccountSummary.createdAt(),
userAccountSummary.updatedAt()
);
}
}
