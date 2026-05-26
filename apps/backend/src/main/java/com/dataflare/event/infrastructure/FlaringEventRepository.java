package com.dataflare.event.infrastructure;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FlaringEventRepository extends JpaRepository<FlaringEventEntity, UUID>, JpaSpecificationExecutor<FlaringEventEntity> {
}