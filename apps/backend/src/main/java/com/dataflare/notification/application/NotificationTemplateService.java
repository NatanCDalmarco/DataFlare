package com.dataflare.notification.application;

import com.dataflare.event.application.FlaringEventDetail;
import com.dataflare.notification.domain.NotificationTemplateType;
import org.springframework.stereotype.Service;

@Service
public class NotificationTemplateService {

    public NotificationContent render(
        NotificationTemplateType templateType,
        FlaringEventDetail event,
        NotificationDecisionContext decisionContext
    ) {
        return switch (templateType) {
            case EVENT_SUBMITTED -> new NotificationContent(
                "[DataFlare] Event submitted for review - " + event.unitCode() + " / " + event.equipmentCode(),
                "A flaring event has been submitted for review.\n\n"
                    + eventSummary(event)
                    + "Submitted At: " + safe(event.submittedAt()) + "\n"
                    + "Current Status: " + event.status() + "\n"
            );
            case WORKFLOW_SENT_BACK -> new NotificationContent(
                "[DataFlare] Event sent back - " + event.unitCode() + " / " + event.equipmentCode(),
                workflowDecisionBody("The event was sent back for clarification.", event, decisionContext)
            );
            case WORKFLOW_APPROVED -> new NotificationContent(
                "[DataFlare] Event approved - " + event.unitCode() + " / " + event.equipmentCode(),
                workflowDecisionBody("The event has been approved.", event, decisionContext)
            );
            case WORKFLOW_REJECTED -> new NotificationContent(
                "[DataFlare] Event rejected - " + event.unitCode() + " / " + event.equipmentCode(),
                workflowDecisionBody("The event has been rejected.", event, decisionContext)
            );
        };
    }

    private String workflowDecisionBody(
        String intro,
        FlaringEventDetail event,
        NotificationDecisionContext decisionContext
    ) {
        return intro + "\n\n"
            + eventSummary(event)
            + "Current Status: " + event.status() + "\n"
            + "Workflow Status: " + safe(decisionContext.workflowStatus()) + "\n"
            + "Decision By: " + safe(decisionContext.actorDisplayName()) + " <" + safe(decisionContext.actorEmail()) + ">\n"
            + "Justification: " + safe(decisionContext.justification()) + "\n";
    }

    private String eventSummary(FlaringEventDetail event) {
        return "Event Id: " + event.id() + "\n"
            + "Unit: " + event.unitCode() + " - " + event.unitName() + "\n"
            + "Equipment: " + event.equipmentCode() + " - " + event.equipmentName() + "\n"
            + "Reason: " + event.reasonCode() + " - " + event.reasonName() + "\n"
            + "Occurred At: " + safe(event.occurredAt()) + "\n"
            + "Burned Volume: " + event.burnedVolume() + "\n"
            + "Description: " + event.description() + "\n";
    }

    private String safe(Object value) {
        return value == null ? "-" : value.toString();
    }
}