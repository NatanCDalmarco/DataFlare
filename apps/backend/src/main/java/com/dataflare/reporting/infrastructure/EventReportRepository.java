package com.dataflare.reporting.infrastructure;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EventReportRepository extends JpaRepository<EventReportEntity, UUID>, JpaSpecificationExecutor<EventReportEntity> {
}