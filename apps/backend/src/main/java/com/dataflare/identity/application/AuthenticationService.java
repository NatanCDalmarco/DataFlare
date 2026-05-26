package com.dataflare.identity.application;

import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.platform.observability.ApplicationMetrics;
import com.dataflare.identity.infrastructure.RefreshTokenEntity;
import com.dataflare.identity.infrastructure.RefreshTokenRepository;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

	private final UserAccountRepository userAccountRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenService jwtTokenService;
	private final RefreshTokenGenerator refreshTokenGenerator;
	private final IdentityProperties identityProperties;
	private final ApplicationMetrics applicationMetrics;

	public AuthenticationService(
		UserAccountRepository userAccountRepository,
		RefreshTokenRepository refreshTokenRepository,
		PasswordEncoder passwordEncoder,
		JwtTokenService jwtTokenService,
		RefreshTokenGenerator refreshTokenGenerator,
		IdentityProperties identityProperties,
		ApplicationMetrics applicationMetrics
	) {
		this.userAccountRepository = userAccountRepository;
		this.refreshTokenRepository = refreshTokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenService = jwtTokenService;
		this.refreshTokenGenerator = refreshTokenGenerator;
		this.identityProperties = identityProperties;
		this.applicationMetrics = applicationMetrics;
	}

	@Transactional
	public AuthSession login(String email, String password) {
		try {
			UserAccountEntity userAccount = userAccountRepository.findByEmailIgnoreCase(email.trim().toLowerCase())
				.orElseThrow(InvalidCredentialsException::new);

			ensureActive(userAccount);

			if (!passwordEncoder.matches(password, userAccount.getPasswordHash())) {
				throw new InvalidCredentialsException();
			}

			AuthSession authSession = issueSession(userAccount, null);
			applicationMetrics.recordAuthenticationAttempt("password", "success");
			return authSession;
		}
		catch (RuntimeException exception) {
			applicationMetrics.recordAuthenticationAttempt("password", outcomeFor(exception));
			throw exception;
		}
	}

	@Transactional
	public AuthSession refresh(String refreshToken) {
		try {
			String tokenHash = refreshTokenGenerator.hash(refreshToken.trim());
			RefreshTokenEntity storedToken = refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(tokenHash)
				.orElseThrow(InvalidRefreshTokenException::new);

			if (storedToken.getExpiresAt().isBefore(Instant.now())) {
				throw new InvalidRefreshTokenException();
			}

			UserAccountEntity userAccount = storedToken.getUserAccount();
			ensureActive(userAccount);

			storedToken.setRevokedAt(Instant.now());
			AuthSession authSession = issueSession(userAccount, storedToken);
			applicationMetrics.recordAuthenticationAttempt("refresh_token", "success");
			return authSession;
		}
		catch (RuntimeException exception) {
			applicationMetrics.recordAuthenticationAttempt("refresh_token", outcomeFor(exception));
			throw exception;
		}
	}

	@Transactional(readOnly = true)
	public AuthenticatedUser getCurrentUser(UUID userId) {
		UserAccountEntity userAccount = userAccountRepository.findById(userId)
			.orElseThrow(InvalidAccessTokenException::new);

		ensureActive(userAccount);
		return toAuthenticatedUser(userAccount);
	}

	private AuthSession issueSession(UserAccountEntity userAccount, RefreshTokenEntity rotatedToken) {
		JwtAccessToken accessToken = jwtTokenService.issueAccessToken(userAccount);
		String rawRefreshToken = refreshTokenGenerator.generate();
		RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
		refreshTokenEntity.setUserAccount(userAccount);
		refreshTokenEntity.setTokenHash(refreshTokenGenerator.hash(rawRefreshToken));
		refreshTokenEntity.setExpiresAt(Instant.now().plus(identityProperties.getToken().getRefreshTokenTtl()));

		if (rotatedToken != null) {
			refreshTokenRepository.save(rotatedToken);
		}
		refreshTokenRepository.save(refreshTokenEntity);

		return new AuthSession(
			accessToken.value(),
			accessToken.expiresAt(),
			rawRefreshToken,
			refreshTokenEntity.getExpiresAt(),
			toAuthenticatedUser(userAccount)
		);
	}

	private void ensureActive(UserAccountEntity userAccount) {
		if (userAccount.getStatus() != UserStatus.ACTIVE) {
			throw new UserInactiveException();
		}
	}

	private AuthenticatedUser toAuthenticatedUser(UserAccountEntity userAccount) {
		return new AuthenticatedUser(
			userAccount.getId(),
			userAccount.getEmail(),
			userAccount.getDisplayName(),
			Set.copyOf(userAccount.getRoles())
		);
	}

	private String outcomeFor(RuntimeException exception) {
		if (exception instanceof InvalidCredentialsException || exception instanceof InvalidRefreshTokenException) {
			return "invalid_credentials";
		}
		if (exception instanceof UserInactiveException) {
			return "inactive_user";
		}
		return "error";
	}
}
