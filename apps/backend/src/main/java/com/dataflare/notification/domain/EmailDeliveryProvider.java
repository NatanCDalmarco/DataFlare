package com.dataflare.notification.domain;

public interface EmailDeliveryProvider {

    void send(NotificationEmail notificationEmail);
}