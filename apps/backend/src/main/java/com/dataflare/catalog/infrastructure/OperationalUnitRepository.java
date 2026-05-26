package com.dataflare.catalog.infrastructure;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OperationalUnitRepository extends JpaRepository<OperationalUnitEntity, UUID>, JpaSpecificationExecutor<OperationalUnitEntity> {

Optional<OperationalUnitEntity> findByCodeIgnoreCase(String code);

Optional<OperationalUnitEntity> findByNameIgnoreCase(String name);
}