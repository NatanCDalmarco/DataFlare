package com.dataflare.catalog.infrastructure;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReasonCatalogRepository extends JpaRepository<ReasonCatalogEntity, UUID>, JpaSpecificationExecutor<ReasonCatalogEntity> {

Optional<ReasonCatalogEntity> findByCodeIgnoreCase(String code);

Optional<ReasonCatalogEntity> findByNameIgnoreCase(String name);
}