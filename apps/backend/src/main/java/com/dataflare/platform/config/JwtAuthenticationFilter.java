package com.dataflare.platform.config;

import com.dataflare.identity.application.AuthenticationService;
import com.dataflare.identity.application.InvalidAccessTokenException;
import com.dataflare.identity.application.JwtTokenService;
import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.platform.error.ApiErrorResponseWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtTokenService jwtTokenService;
	private final AuthenticationService authenticationService;
	private final ApiErrorResponseWriter apiErrorResponseWriter;

	public JwtAuthenticationFilter(
		JwtTokenService jwtTokenService,
		AuthenticationService authenticationService,
		ApiErrorResponseWriter apiErrorResponseWriter
	) {
		this.jwtTokenService = jwtTokenService;
		this.authenticationService = authenticationService;
		this.apiErrorResponseWriter = apiErrorResponseWriter;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
		throws ServletException, IOException {
		String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		try {
			String token = authorizationHeader.substring(7);
			AuthenticatedUser authenticatedUser = authenticationService.getCurrentUser(jwtTokenService.extractUserId(token));
			UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
				authenticatedUser,
				null,
				authenticatedUser.authorities()
			);
			authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authenticationToken);
			filterChain.doFilter(request, response);
		}
		catch (InvalidAccessTokenException exception) {
			SecurityContextHolder.clearContext();
			apiErrorResponseWriter.write(response, HttpStatus.UNAUTHORIZED, "INVALID_ACCESS_TOKEN", exception.getMessage());
		}
	}
}
