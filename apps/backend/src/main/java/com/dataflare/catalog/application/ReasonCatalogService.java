package com.dataflare.catalog.application;

import com.dataflare.catalog.domain.CatalogStatus;
import com.dataflare.catalog.infrastructure.ReasonCatalogEntity;
import com.dataflare.catalog.infrastructure.ReasonCatalogRepository;
import java.util.ArrayList;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReasonCatalogService {

private final ReasonCatalogRepository reasonCatalogRepository;

public ReasonCatalogService(ReasonCatalogRepository reasonCatalogRepository) {
this.reasonCatalogRepository = reasonCatalogRepository;
}

@Transactional(readOnly = true)
public Page<ReasonSummary> listReasons(CatalogStatus status, String search, Pageable pageable) {
return reasonCatalogRepository.findAll(withFilters(status, search), pageable)
.map(this::toSummary);
}

@Transactional(readOnly = true)
public ReasonSummary getReason(UUID reasonId) {
return toSummary(findReasonEntity(reasonId));
}

@Transactional
public ReasonSummary createReason(String code, String name, String description, CatalogStatus status) {
String normalizedCode = normalizeCode(code);
String normalizedName = normalizeName(name);
String normalizedDescription = normalizeDescription(description);
assertUniqueCode(normalizedCode, null);
assertUniqueName(normalizedName, null);

ReasonCatalogEntity reason = new ReasonCatalogEntity();
reason.setCode(normalizedCode);
reason.setName(normalizedName);
reason.setDescription(normalizedDescription);
reason.setStatus(status);
return toSummary(reasonCatalogRepository.save(reason));
}

@Transactional
public ReasonSummary updateReason(UUID reasonId, String code, String name, String description, CatalogStatus status) {
ReasonCatalogEntity reason = findReasonEntity(reasonId);
String normalizedCode = normalizeCode(code);
String normalizedName = normalizeName(name);
String normalizedDescription = normalizeDescription(description);
assertUniqueCode(normalizedCode, reasonId);
assertUniqueName(normalizedName, reasonId);

reason.setCode(normalizedCode);
reason.setName(normalizedName);
reason.setDescription(normalizedDescription);
reason.setStatus(status);
return toSummary(reasonCatalogRepository.save(reason));
}

@Transactional(readOnly = true)
public ReasonSummary requireActiveReason(UUID reasonId) {
ReasonSummary reason = getReason(reasonId);
if (reason.status() != CatalogStatus.ACTIVE) {
throw new CatalogItemInactiveException("reason", reasonId);
}
return reason;
}

private ReasonCatalogEntity findReasonEntity(UUID reasonId) {
return reasonCatalogRepository.findById(reasonId)
.orElseThrow(() -> new CatalogItemNotFoundException("reason", reasonId));
}

private ReasonSummary toSummary(ReasonCatalogEntity entity) {
return new ReasonSummary(
entity.getId(),
entity.getCode(),
entity.getName(),
entity.getDescription(),
entity.getStatus(),
entity.getCreatedAt(),
entity.getUpdatedAt()
);
}

private void assertUniqueCode(String code, UUID currentId) {
reasonCatalogRepository.findByCodeIgnoreCase(code)
.filter(existing -> !existing.getId().equals(currentId))
.ifPresent(existing -> {
throw new CatalogItemAlreadyExistsException("reason", "code", code);
});
}

private void assertUniqueName(String name, UUID currentId) {
reasonCatalogRepository.findByNameIgnoreCase(name)
.filter(existing -> !existing.getId().equals(currentId))
.ifPresent(existing -> {
throw new CatalogItemAlreadyExistsException("reason", "name", name);
});
}

private String normalizeCode(String code) {
return code.trim().toUpperCase();
}

private String normalizeName(String name) {
return name.trim();
}

private String normalizeDescription(String description) {
if (description == null || description.isBlank()) {
return null;
}
return description.trim();
}

private Specification<ReasonCatalogEntity> withFilters(CatalogStatus status, String search) {
return (root, query, criteriaBuilder) -> {
var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
if (status != null) {
predicates.add(criteriaBuilder.equal(root.get("status"), status));
}
if (search != null && !search.isBlank()) {
String pattern = "%" + search.trim().toLowerCase() + "%";
predicates.add(criteriaBuilder.or(
criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), pattern),
criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
criteriaBuilder.like(criteriaBuilder.lower(criteriaBuilder.coalesce(root.get("description"), "")), pattern)
));
}
return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
};
}
}