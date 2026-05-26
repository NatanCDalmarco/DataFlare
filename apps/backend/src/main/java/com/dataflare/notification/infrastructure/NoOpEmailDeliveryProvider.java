package com.dataflare.notification.infrastructure;

import com.dataflare.notification.domain.EmailDeliveryProvider;
import com.dataflare.notification.domain.NotificationEmail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoOpEmailDeliveryProvider implements EmailDeliveryProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(NoOpEmailDeliveryProvider.class);

    @Override
    public void send(NotificationEmail notificationEmail) {
        LOGGER.info("Skipping notification delivery because no mail sender is configured for {}", notificationEmail.to());
    }
}