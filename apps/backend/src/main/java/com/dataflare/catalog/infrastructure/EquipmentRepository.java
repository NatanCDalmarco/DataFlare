package com.dataflare.catalog.infrastructure;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EquipmentRepository extends JpaRepository<EquipmentEntity, UUID>, JpaSpecificationExecutor<EquipmentEntity> {

Optional<EquipmentEntity> findByCodeIgnoreCase(String code);

Optional<EquipmentEntity> findByUnit_IdAndNameIgnoreCase(UUID unitId, String name);
}