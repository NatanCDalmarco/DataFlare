package com.dataflare.identity.application;

import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class IdentityUserFacade {

private final UserAdministrationService userAdministrationService;

public IdentityUserFacade(UserAdministrationService userAdministrationService) {
this.userAdministrationService = userAdministrationService;
}

@Transactional(readOnly = true)
public UserAccountSummary getUserSummary(UUID userId) {
return userAdministrationService.getUser(userId);
}

	@Transactional(readOnly = true)
	public List<UserAccountSummary> listActiveUsersByRole(RoleName roleName) {
		return userAdministrationService.listUsers(UserStatus.ACTIVE, roleName, null, Pageable.unpaged()).getContent();
	}
}
