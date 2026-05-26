package com.dataflare.catalog.application;

import com.dataflare.catalog.domain.CatalogStatus;
import com.dataflare.catalog.infrastructure.EquipmentEntity;
import com.dataflare.catalog.infrastructure.EquipmentRepository;
import com.dataflare.catalog.infrastructure.OperationalUnitEntity;
import java.util.ArrayList;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EquipmentService {

private final EquipmentRepository equipmentRepository;
private final OperationalUnitService operationalUnitService;

public EquipmentService(EquipmentRepository equipmentRepository, OperationalUnitService operationalUnitService) {
this.equipmentRepository = equipmentRepository;
this.operationalUnitService = operationalUnitService;
}

@Transactional(readOnly = true)
public Page<EquipmentSummary> listEquipment(CatalogStatus status, UUID unitId, String search, Pageable pageable) {
return equipmentRepository.findAll(withFilters(status, unitId, search), pageable)
.map(this::toSummary);
}

@Transactional(readOnly = true)
public EquipmentSummary getEquipment(UUID equipmentId) {
return toSummary(findEquipmentEntity(equipmentId));
}

@Transactional
public EquipmentSummary createEquipment(UUID unitId, String code, String name, CatalogStatus status) {
OperationalUnitEntity unit = operationalUnitService.findUnitEntity(unitId);
String normalizedCode = normalizeCode(code);
String normalizedName = normalizeName(name);
assertUniqueCode(normalizedCode, null);
assertUniqueNameWithinUnit(unitId, normalizedName, null);

EquipmentEntity equipment = new EquipmentEntity();
equipment.setUnit(unit);
equipment.setCode(normalizedCode);
equipment.setName(normalizedName);
equipment.setStatus(status);
return toSummary(equipmentRepository.save(equipment));
}

@Transactional
public EquipmentSummary updateEquipment(UUID equipmentId, UUID unitId, String code, String name, CatalogStatus status) {
EquipmentEntity equipment = findEquipmentEntity(equipmentId);
OperationalUnitEntity unit = operationalUnitService.findUnitEntity(unitId);
String normalizedCode = normalizeCode(code);
String normalizedName = normalizeName(name);
assertUniqueCode(normalizedCode, equipmentId);
assertUniqueNameWithinUnit(unitId, normalizedName, equipmentId);

equipment.setUnit(unit);
equipment.setCode(normalizedCode);
equipment.setName(normalizedName);
equipment.setStatus(status);
return toSummary(equipmentRepository.save(equipment));
}

@Transactional(readOnly = true)
public EquipmentSummary requireActiveEquipment(UUID equipmentId) {
EquipmentSummary equipment = getEquipment(equipmentId);
if (equipment.status() != CatalogStatus.ACTIVE) {
throw new CatalogItemInactiveException("equipment", equipmentId);
}
return equipment;
}

private EquipmentEntity findEquipmentEntity(UUID equipmentId) {
return equipmentRepository.findById(equipmentId)
.orElseThrow(() -> new CatalogItemNotFoundException("equipment", equipmentId));
}

private EquipmentSummary toSummary(EquipmentEntity entity) {
return new EquipmentSummary(
entity.getId(),
entity.getUnit().getId(),
entity.getUnit().getCode(),
entity.getUnit().getName(),
entity.getCode(),
entity.getName(),
entity.getStatus(),
entity.getCreatedAt(),
entity.getUpdatedAt()
);
}

private void assertUniqueCode(String code, UUID currentId) {
equipmentRepository.findByCodeIgnoreCase(code)
.filter(existing -> !existing.getId().equals(currentId))
.ifPresent(existing -> {
throw new CatalogItemAlreadyExistsException("equipment", "code", code);
});
}

private void assertUniqueNameWithinUnit(UUID unitId, String name, UUID currentId) {
equipmentRepository.findByUnit_IdAndNameIgnoreCase(unitId, name)
.filter(existing -> !existing.getId().equals(currentId))
.ifPresent(existing -> {
throw new CatalogItemAlreadyExistsException("equipment", "name", name);
});
}

private String normalizeCode(String code) {
return code.trim().toUpperCase();
}

private String normalizeName(String name) {
return name.trim();
}

private Specification<EquipmentEntity> withFilters(CatalogStatus status, UUID unitId, String search) {
return (root, query, criteriaBuilder) -> {
query.distinct(true);
var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
var unitJoin = root.join("unit");
if (status != null) {
predicates.add(criteriaBuilder.equal(root.get("status"), status));
}
if (unitId != null) {
predicates.add(criteriaBuilder.equal(unitJoin.get("id"), unitId));
}
if (search != null && !search.isBlank()) {
String pattern = "%" + search.trim().toLowerCase() + "%";
predicates.add(criteriaBuilder.or(
criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), pattern),
criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
criteriaBuilder.like(criteriaBuilder.lower(unitJoin.get("code")), pattern),
criteriaBuilder.like(criteriaBuilder.lower(unitJoin.get("name")), pattern)
));
}
return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
};
}
}