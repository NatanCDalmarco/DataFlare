package com.dataflare.identity.application;

import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.identity.infrastructure.UserAccountEntity;
import com.dataflare.identity.infrastructure.UserAccountRepository;
import jakarta.persistence.criteria.JoinType;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdministrationService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAdministrationService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<UserAccountSummary> listUsers(UserStatus status, RoleName role, String search, Pageable pageable) {
        return userAccountRepository.findAll(withFilters(status, role, search), pageable)
            .map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public UserAccountSummary getUser(UUID userId) {
        return toSummary(findUser(userId));
    }

    @Transactional
    public UserAccountSummary createUser(String email, String displayName, String password, UserStatus status, Set<RoleName> roles) {
        String normalizedEmail = normalizeEmail(email);
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new UserAlreadyExistsException(normalizedEmail);
        }

        UserAccountEntity userAccount = new UserAccountEntity();
        userAccount.setEmail(normalizedEmail);
        userAccount.setDisplayName(displayName.trim());
        userAccount.setPasswordHash(passwordEncoder.encode(password));
        userAccount.setStatus(status);
        userAccount.setRoles(normalizeRoles(roles));
        return toSummary(userAccountRepository.save(userAccount));
    }

    @Transactional
    public UserAccountSummary updateUser(UUID userId, String displayName, UserStatus status, Set<RoleName> roles, AuthenticatedUser actor) {
        UserAccountEntity userAccount = findUser(userId);
        Set<RoleName> normalizedRoles = normalizeRoles(roles);
        guardAgainstAdminSelfLockout(userAccount, actor, status, normalizedRoles);
        userAccount.setDisplayName(displayName.trim());
        userAccount.setStatus(status);
        userAccount.setRoles(normalizedRoles);
        return toSummary(userAccountRepository.save(userAccount));
    }

    private UserAccountEntity findUser(UUID userId) {
        return userAccountRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private Set<RoleName> normalizeRoles(Set<RoleName> roles) {
        return new LinkedHashSet<>(EnumSet.copyOf(roles));
    }

    private void guardAgainstAdminSelfLockout(UserAccountEntity userAccount, AuthenticatedUser actor, UserStatus status, Set<RoleName> roles) {
        if (!userAccount.getId().equals(actor.userId())) {
            return;
        }
        if (status != UserStatus.ACTIVE) {
            throw new SelfAdministrationConflictException("Administrators cannot deactivate their own account.");
        }
        if (!roles.contains(RoleName.ADMIN)) {
            throw new SelfAdministrationConflictException("Administrators cannot remove their own ADMIN role.");
        }
    }

    private UserAccountSummary toSummary(UserAccountEntity entity) {
        return new UserAccountSummary(
            entity.getId(),
            entity.getEmail(),
            entity.getDisplayName(),
            entity.getStatus(),
            Set.copyOf(entity.getRoles()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private Specification<UserAccountEntity> withFilters(UserStatus status, RoleName role, String search) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (role != null) {
                predicates.add(criteriaBuilder.equal(root.join("roles", JoinType.LEFT), role));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("displayName")), pattern)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
}