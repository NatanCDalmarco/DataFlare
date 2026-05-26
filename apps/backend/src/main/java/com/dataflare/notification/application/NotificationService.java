package com.dataflare.notification.application;

import com.dataflare.event.application.EventNotificationFacade;
import com.dataflare.event.application.FlaringEventDetail;
import com.dataflare.identity.application.IdentityUserFacade;
import com.dataflare.identity.application.UserAccountSummary;
import com.dataflare.identity.domain.RoleName;
import com.dataflare.identity.domain.UserStatus;
import com.dataflare.notification.domain.EmailDeliveryProvider;
import com.dataflare.notification.domain.NotificationEmail;
import com.dataflare.notification.domain.NotificationTemplateType;
import com.dataflare.platform.observability.ApplicationMetrics;
import com.dataflare.workflow.application.WorkflowDecisionDetail;
import com.dataflare.workflow.application.WorkflowDetail;
import com.dataflare.workflow.application.WorkflowNotificationFacade;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    private final EmailDeliveryProvider emailDeliveryProvider;
    private final NotificationTemplateService notificationTemplateService;
    private final IdentityUserFacade identityUserFacade;
    private final EventNotificationFacade eventNotificationFacade;
    private final WorkflowNotificationFacade workflowNotificationFacade;
    private final ApplicationMetrics applicationMetrics;

    public NotificationService(
        EmailDeliveryProvider emailDeliveryProvider,
        NotificationTemplateService notificationTemplateService,
        IdentityUserFacade identityUserFacade,
        EventNotificationFacade eventNotificationFacade,
        WorkflowNotificationFacade workflowNotificationFacade,
        ApplicationMetrics applicationMetrics
    ) {
        this.emailDeliveryProvider = emailDeliveryProvider;
        this.notificationTemplateService = notificationTemplateService;
        this.identityUserFacade = identityUserFacade;
        this.eventNotificationFacade = eventNotificationFacade;
        this.workflowNotificationFacade = workflowNotificationFacade;
        this.applicationMetrics = applicationMetrics;
    }

    @Transactional(readOnly = true)
    public void notifyEventSubmitted(UUID eventId) {
        FlaringEventDetail event = eventNotificationFacade.getEvent(eventId);
        NotificationTemplateType templateType = NotificationTemplateType.EVENT_SUBMITTED;
        NotificationContent content = notificationTemplateService.render(templateType, event, null);
        Map<String, UserAccountSummary> recipients = new LinkedHashMap<>();
        addRecipients(recipients, identityUserFacade.listActiveUsersByRole(RoleName.SUPERVISOR));
        addRecipients(recipients, identityUserFacade.listActiveUsersByRole(RoleName.MANAGER));
        recipients.values().forEach(recipient -> deliver(recipient.email(), templateType, content));
    }

    @Transactional(readOnly = true)
    public void notifyWorkflowSentBack(UUID eventId) {
        notifyWorkflowDecision(eventId, NotificationTemplateType.WORKFLOW_SENT_BACK);
    }

    @Transactional(readOnly = true)
    public void notifyWorkflowApproved(UUID eventId) {
        notifyWorkflowDecision(eventId, NotificationTemplateType.WORKFLOW_APPROVED);
    }

    @Transactional(readOnly = true)
    public void notifyWorkflowRejected(UUID eventId) {
        notifyWorkflowDecision(eventId, NotificationTemplateType.WORKFLOW_REJECTED);
    }

    private void notifyWorkflowDecision(UUID eventId, NotificationTemplateType templateType) {
        FlaringEventDetail event = eventNotificationFacade.getEvent(eventId);
        WorkflowDetail workflow = workflowNotificationFacade.getWorkflow(eventId);
        NotificationDecisionContext decisionContext = toDecisionContext(workflow);
        NotificationContent content = notificationTemplateService.render(templateType, event, decisionContext);

        Map<String, UserAccountSummary> recipients = new LinkedHashMap<>();
        addRecipientIfActive(recipients, event.createdByUserId());
        addRecipientIfActive(recipients, event.submittedByUserId());

        recipients.values().forEach(recipient -> deliver(recipient.email(), templateType, content));
    }

    private void addRecipientIfActive(Map<String, UserAccountSummary> recipients, UUID userId) {
        if (userId == null) {
            return;
        }
        UserAccountSummary user = identityUserFacade.getUserSummary(userId);
        if (user.status() == UserStatus.ACTIVE) {
            recipients.putIfAbsent(user.email(), user);
        }
    }

    private void addRecipients(Map<String, UserAccountSummary> recipients, List<UserAccountSummary> users) {
        users.stream()
            .filter(user -> user.status() == UserStatus.ACTIVE)
            .forEach(user -> recipients.putIfAbsent(user.email(), user));
    }

    private NotificationDecisionContext toDecisionContext(WorkflowDetail workflow) {
        WorkflowDecisionDetail latestDecision = workflow.decisions().isEmpty()
            ? null
            : workflow.decisions().get(workflow.decisions().size() - 1);

        return new NotificationDecisionContext(
            workflow.status(),
            latestDecision == null ? null : latestDecision.actorDisplayName(),
            latestDecision == null ? null : latestDecision.actorEmail(),
            latestDecision == null ? null : latestDecision.justification()
        );
    }

    private void deliver(String recipientEmail, NotificationTemplateType templateType, NotificationContent content) {
        try {
            emailDeliveryProvider.send(new NotificationEmail(recipientEmail, content.subject(), content.body()));
            applicationMetrics.recordNotificationDelivery(templateType.name(), "success");
            LOGGER.atInfo()
                .addKeyValue("templateType", templateType.name())
                .addKeyValue("recipientEmail", recipientEmail)
                .log("Notification delivery completed");
        } catch (RuntimeException exception) {
            applicationMetrics.recordNotificationDelivery(templateType.name(), "failure");
            LOGGER.atWarn()
                .addKeyValue("templateType", templateType.name())
                .addKeyValue("recipientEmail", recipientEmail)
                .setCause(exception)
                .log("Notification delivery failed");
        }
    }
}