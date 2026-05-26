package com.dataflare.platform.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMetrics {

	private final MeterRegistry meterRegistry;

	public ApplicationMetrics(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public void recordAuthenticationAttempt(String grantType, String outcome) {
		Counter.builder("dataflare.authentication.attempts")
			.description("Authentication attempts by grant type and outcome")
			.tag("grant_type", grantType)
			.tag("outcome", outcome)
			.register(meterRegistry)
			.increment();
	}

	public void recordNotificationDelivery(String templateType, String outcome) {
		Counter.builder("dataflare.notification.deliveries")
			.description("Notification delivery attempts by template and outcome")
			.tag("template", templateType)
			.tag("outcome", outcome)
			.register(meterRegistry)
			.increment();
	}
}