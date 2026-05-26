package com.dataflare.notification.domain;

public record NotificationEmail(
    String to,
    String subject,
    String body
) {
}