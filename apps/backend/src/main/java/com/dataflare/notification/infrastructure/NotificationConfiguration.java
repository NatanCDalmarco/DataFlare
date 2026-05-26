package com.dataflare.notification.infrastructure;

import com.dataflare.notification.application.NotificationProperties;
import com.dataflare.notification.domain.EmailDeliveryProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
@EnableConfigurationProperties(NotificationProperties.class)
public class NotificationConfiguration {

	@Bean
	@ConditionalOnBean(JavaMailSender.class)
	EmailDeliveryProvider smtpEmailDeliveryProvider(
		JavaMailSender javaMailSender,
		NotificationProperties notificationProperties
	) {
		return new SmtpEmailDeliveryProvider(javaMailSender, notificationProperties);
	}

	@Bean
	@ConditionalOnMissingBean(EmailDeliveryProvider.class)
	EmailDeliveryProvider noOpEmailDeliveryProvider() {
		return new NoOpEmailDeliveryProvider();
	}
}