package com.dataflare.notification.application;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dataflare.event.application.FlaringEventDetail;
import com.dataflare.event.domain.EventStatus;
import com.dataflare.notification.domain.NotificationTemplateType;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTemplateServiceTest {

    private final NotificationTemplateService notificationTemplateService = new NotificationTemplateService();

    @Test
    void rendersSubmittedTemplateWithEventSummary() {
        FlaringEventDetail event = sampleEvent(EventStatus.SUBMITTED);

        NotificationContent content = notificationTemplateService.render(NotificationTemplateType.EVENT_SUBMITTED, event, null);

        assertTrue(content.subject().contains("Event submitted for review"));
        assertTrue(content.body().contains(event.unitCode()));
        assertTrue(content.body().contains(event.equipmentCode()));
        assertTrue(content.body().contains(event.description()));
    }

    @Test
    void rendersDecisionTemplateWithJustificationAndActor() {
        FlaringEventDetail event = sampleEvent(EventStatus.SENT_BACK);
        NotificationDecisionContext decisionContext = new NotificationDecisionContext(
            WorkflowStatus.SENT_BACK,
            "Local Supervisor",
            "supervisor@dataflare.local",
            "Please correct the reported volume."
        );

        NotificationContent content = notificationTemplateService.render(NotificationTemplateType.WORKFLOW_SENT_BACK, event, decisionContext);

        assertTrue(content.subject().contains("Event sent back"));
        assertTrue(content.body().contains("Local Supervisor"));
        assertTrue(content.body().contains("Please correct the reported volume."));
        assertTrue(content.body().contains("Workflow Status: SENT_BACK"));
    }

    private FlaringEventDetail sampleEvent(EventStatus status) {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-03-24T10:15:00Z");
        return new FlaringEventDetail(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "UNIT-01",
            "Unit 01",
            UUID.randomUUID(),
            "EQ-01",
            "Equipment 01",
            UUID.randomUUID(),
            "REASON-01",
            "Routine Venting",
            now,
            new BigDecimal("17.500"),
            "Template validation event",
            status,
            userId,
            userId,
            userId,
            now,
            now,
            now
        );
    }
}