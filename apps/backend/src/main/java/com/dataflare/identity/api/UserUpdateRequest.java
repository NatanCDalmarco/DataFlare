package com.dataflare.identity.api;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UserUpdateRequest(
@NotBlank @Size(max = 150) String displayName,
@NotNull UserStatus status,
@NotEmpty Set<RoleName> roles
) {
}
