package com.dataflare.notification.infrastructure;

import com.dataflare.notification.application.NotificationProperties;
import com.dataflare.notification.domain.EmailDeliveryProvider;
import com.dataflare.notification.domain.NotificationEmail;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

public class SmtpEmailDeliveryProvider implements EmailDeliveryProvider {

    private final JavaMailSender javaMailSender;
    private final NotificationProperties notificationProperties;

    public SmtpEmailDeliveryProvider(JavaMailSender javaMailSender, NotificationProperties notificationProperties) {
        this.javaMailSender = javaMailSender;
        this.notificationProperties = notificationProperties;
    }

    @Override
    public void send(NotificationEmail notificationEmail) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(notificationProperties.getFromAddress());
        mailMessage.setTo(notificationEmail.to());
        mailMessage.setSubject(notificationEmail.subject());
        mailMessage.setText(notificationEmail.body());
        javaMailSender.send(mailMessage);
    }
}