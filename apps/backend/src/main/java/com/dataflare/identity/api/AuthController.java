package com.dataflare.identity.api;

import com.dataflare.identity.application.AuthenticationService;
import com.dataflare.identity.domain.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Identity authentication endpoints for phase 1.")
public class AuthController {

	private final AuthenticationService authenticationService;

	public AuthController(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

	@PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Authenticate a user and issue access and refresh tokens.")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return AuthResponse.from(authenticationService.login(request.email(), request.password()));
	}

	@PostMapping(path = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Rotate a refresh token and issue a new access token.")
	public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return AuthResponse.from(authenticationService.refresh(request.refreshToken()));
	}

	@GetMapping("/me")
	@Operation(summary = "Return the current authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
	public CurrentUserResponse me(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
		return CurrentUserResponse.from(authenticatedUser);
	}
}
