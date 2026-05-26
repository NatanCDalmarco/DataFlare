package com.dataflare.reporting.infrastructure;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.workflow.domain.WorkflowStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(schema = "reporting", name = "event_report")
public class EventReportEntity {

    @Id
    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "unit_id", nullable = false)
    private UUID unitId;

    @Column(name = "unit_code", nullable = false, length = 64)
    private String unitCode;

    @Column(name = "unit_name", nullable = false, length = 255)
    private String unitName;

    @Column(name = "equipment_id", nullable = false)
    private UUID equipmentId;

    @Column(name = "equipment_code", nullable = false, length = 64)
    private String equipmentCode;

    @Column(name = "equipment_name", nullable = false, length = 255)
    private String equipmentName;

    @Column(name = "reason_id", nullable = false)
    private UUID reasonId;

    @Column(name = "reason_code", nullable = false, length = 64)
    private String reasonCode;

    @Column(name = "reason_name", nullable = false, length = 255)
    private String reasonName;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "burned_volume", nullable = false, precision = 18, scale = 3)
    private BigDecimal burnedVolume;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_status", nullable = false, length = 32)
    private EventStatus eventStatus;

    @Column(name = "workflow_id")
    private UUID workflowId;

    @Enumerated(EnumType.STRING)
    @Column(name = "workflow_status", length = 32)
    private WorkflowStatus workflowStatus;

    @Column(name = "submission_count", nullable = false)
    private int submissionCount;

    @Column(name = "attachment_count", nullable = false)
    private int attachmentCount;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "last_workflow_action_at")
    private Instant lastWorkflowActionAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}