package com.dataflare.identity.api;

import com.dataflare.identity.application.UserAdministrationService;
import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "Identity administration endpoints for phase 1.")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

private final UserAdministrationService userAdministrationService;

public UserController(UserAdministrationService userAdministrationService) {
this.userAdministrationService = userAdministrationService;
}

@GetMapping
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "List users with pagination and optional identity filters.")
public PageResponse<UserSummaryResponse> listUsers(
@RequestParam(required = false) UserStatus status,
@RequestParam(required = false) RoleName role,
@RequestParam(required = false) String search,
@PageableDefault(size = 20) Pageable pageable
) {
return PageResponse.from(userAdministrationService.listUsers(status, role, search, pageable).map(UserSummaryResponse::from));
}

@GetMapping("/{userId}")
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Return one managed user by id.")
public UserDetailResponse getUser(@Parameter(description = "User id") @PathVariable UUID userId) {
return UserDetailResponse.from(UserSummaryResponse.from(userAdministrationService.getUser(userId)));
}

@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
@ResponseStatus(HttpStatus.CREATED)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Create a user with an initial password, status, and role set.")
public UserDetailResponse createUser(@Valid @RequestBody UserCreateRequest request) {
return UserDetailResponse.from(UserSummaryResponse.from(userAdministrationService.createUser(
request.email(),
request.displayName(),
request.password(),
request.status(),
request.roles()
)));
}

@PutMapping(path = "/{userId}", consumes = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Update a user's display name, status, and role assignments.")
public UserDetailResponse updateUser(
@PathVariable UUID userId,
@Valid @RequestBody UserUpdateRequest request,
@AuthenticationPrincipal AuthenticatedUser authenticatedUser
) {
return UserDetailResponse.from(UserSummaryResponse.from(userAdministrationService.updateUser(
userId,
request.displayName(),
request.status(),
request.roles(),
authenticatedUser
)));
}
}
