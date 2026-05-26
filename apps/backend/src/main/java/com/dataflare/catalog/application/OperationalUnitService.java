package com.dataflare.catalog.application;

import com.dataflare.catalog.domain.CatalogStatus;
import com.dataflare.catalog.infrastructure.OperationalUnitEntity;
import com.dataflare.catalog.infrastructure.OperationalUnitRepository;
import java.util.ArrayList;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperationalUnitService {

private final OperationalUnitRepository operationalUnitRepository;

public OperationalUnitService(OperationalUnitRepository operationalUnitRepository) {
this.operationalUnitRepository = operationalUnitRepository;
}

@Transactional(readOnly = true)
public Page<OperationalUnitSummary> listUnits(CatalogStatus status, String search, Pageable pageable) {
return operationalUnitRepository.findAll(withFilters(status, search), pageable)
.map(this::toSummary);
}

@Transactional(readOnly = true)
public OperationalUnitSummary getUnit(UUID unitId) {
return toSummary(findUnitEntity(unitId));
}

@Transactional
public OperationalUnitSummary createUnit(String code, String name, CatalogStatus status) {
String normalizedCode = normalizeCode(code);
String normalizedName = normalizeName(name);
assertUniqueCode(normalizedCode, null);
assertUniqueName(normalizedName, null);

OperationalUnitEntity unit = new OperationalUnitEntity();
unit.setCode(normalizedCode);
unit.setName(normalizedName);
unit.setStatus(status);
return toSummary(operationalUnitRepository.save(unit));
}

@Transactional
public OperationalUnitSummary updateUnit(UUID unitId, String code, String name, CatalogStatus status) {
OperationalUnitEntity unit = findUnitEntity(unitId);
String normalizedCode = normalizeCode(code);
String normalizedName = normalizeName(name);
assertUniqueCode(normalizedCode, unitId);
assertUniqueName(normalizedName, unitId);

unit.setCode(normalizedCode);
unit.setName(normalizedName);
unit.setStatus(status);
return toSummary(operationalUnitRepository.save(unit));
}

@Transactional(readOnly = true)
public OperationalUnitSummary requireActiveUnit(UUID unitId) {
OperationalUnitSummary unit = getUnit(unitId);
if (unit.status() != CatalogStatus.ACTIVE) {
throw new CatalogItemInactiveException("unit", unitId);
}
return unit;
}

OperationalUnitEntity findUnitEntity(UUID unitId) {
return operationalUnitRepository.findById(unitId)
.orElseThrow(() -> new CatalogItemNotFoundException("unit", unitId));
}

private OperationalUnitSummary toSummary(OperationalUnitEntity entity) {
return new OperationalUnitSummary(
entity.getId(),
entity.getCode(),
entity.getName(),
entity.getStatus(),
entity.getCreatedAt(),
entity.getUpdatedAt()
);
}

private void assertUniqueCode(String code, UUID currentId) {
operationalUnitRepository.findByCodeIgnoreCase(code)
.filter(existing -> !existing.getId().equals(currentId))
.ifPresent(existing -> {
throw new CatalogItemAlreadyExistsException("unit", "code", code);
});
}

private void assertUniqueName(String name, UUID currentId) {
operationalUnitRepository.findByNameIgnoreCase(name)
.filter(existing -> !existing.getId().equals(currentId))
.ifPresent(existing -> {
throw new CatalogItemAlreadyExistsException("unit", "name", name);
});
}

private String normalizeCode(String code) {
return code.trim().toUpperCase();
}

private String normalizeName(String name) {
return name.trim();
}

private Specification<OperationalUnitEntity> withFilters(CatalogStatus status, String search) {
return (root, query, criteriaBuilder) -> {
var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
if (status != null) {
predicates.add(criteriaBuilder.equal(root.get("status"), status));
}
if (search != null && !search.isBlank()) {
String pattern = "%" + search.trim().toLowerCase() + "%";
predicates.add(criteriaBuilder.or(
criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), pattern),
criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern)
));
}
return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
};
}
}