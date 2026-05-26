package com.dataflare.identity.application;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import java.util.EnumSet;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LocalAdminSeeder implements ApplicationRunner {

	private final IdentityProperties identityProperties;
	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;

	public LocalAdminSeeder(
		IdentityProperties identityProperties,
		UserAccountRepository userAccountRepository,
		PasswordEncoder passwordEncoder
	) {
		this.identityProperties = identityProperties;
		this.userAccountRepository = userAccountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		IdentityProperties.SeedLocalAdmin seedLocalAdmin = identityProperties.getSeedLocalAdmin();
		if (!seedLocalAdmin.isEnabled() || userAccountRepository.existsByEmailIgnoreCase(seedLocalAdmin.getEmail())) {
			return;
		}

		UserAccountEntity userAccount = new UserAccountEntity();
		userAccount.setEmail(seedLocalAdmin.getEmail().toLowerCase());
		userAccount.setDisplayName(seedLocalAdmin.getDisplayName());
		userAccount.setPasswordHash(passwordEncoder.encode(seedLocalAdmin.getPassword()));
		userAccount.setStatus(UserStatus.ACTIVE);
		userAccount.setRoles(EnumSet.of(RoleName.ADMIN));
		userAccountRepository.save(userAccount);
	}
}
